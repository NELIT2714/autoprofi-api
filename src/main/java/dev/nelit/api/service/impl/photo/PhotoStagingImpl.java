package dev.nelit.api.service.impl.photo;

import dev.nelit.api.dto.photo.PresignedPhoto;
import dev.nelit.api.exception.photo.PhotoInvalidException;
import dev.nelit.api.service.PhotoStaging;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoStagingImpl implements PhotoStaging {

    private static final String TMP = "tmp/";
    private static final String FOLDER = "leads/";
    private static final int MAX_PHOTOS = 15;
    private static final long MAX_SIZE = 20L * 1024 * 1024;
    private static final Map<String, String> EXT = Map.of(
        "image/jpeg", "jpg", "image/png", "png", "image/webp", "webp",
        "image/heic", "heic", "image/heif", "heif");
    private static final Pattern TMP_KEY =
        Pattern.compile("^tmp/[0-9a-f-]{36}\\.(jpg|png|webp|heic|heif)$");

    private final S3Client s3;
    private final S3Presigner presigner;

    @Value("${app.r2.bucket}")
    private String bucket;

    private final ExecutorService executor = Executors.newFixedThreadPool(8);

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }

    @Override
    public List<PresignedPhoto> presign(List<String> contentTypes) {
        return contentTypes.stream().map(type -> {
            String key = TMP + UUID.randomUUID() + "." + EXT.get(type);
            PutObjectRequest put = PutObjectRequest.builder()
                .bucket(bucket).key(key).contentType(type).build();
            String url = presigner.presignPutObject(r -> r
                .signatureDuration(Duration.ofMinutes(30))
                .putObjectRequest(put)).url().toString();
            return new PresignedPhoto(key, url);
        }).toList();
    }

    @Override
    public List<String> commit(List<String> tmpKeys) {
        if (tmpKeys.isEmpty()) return List.of();
        if (tmpKeys.size() > MAX_PHOTOS
            || new HashSet<>(tmpKeys).size() != tmpKeys.size()
            || !tmpKeys.stream().allMatch(k -> TMP_KEY.matcher(k).matches())) {
            throw new PhotoInvalidException();
        }

        List<CompletableFuture<String>> futures = tmpKeys.stream()
            .map(tmp -> CompletableFuture.supplyAsync(() -> move(tmp), executor))
            .toList();

        try {
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        } catch (CompletionException e) {
            delete(futures.stream()
                .filter(f -> f.isDone() && !f.isCompletedExceptionally())
                .map(CompletableFuture::join).toList());
            if (e.getCause() instanceof RuntimeException re) throw re;
            throw e;
        }
        return futures.stream().map(CompletableFuture::join).toList();
    }

    @Override
    public void delete(List<String> keys) {
        keys.forEach(key -> {
            try {
                s3.deleteObject(b -> b.bucket(bucket).key(key));
            } catch (RuntimeException e) {
                log.warn("Failed to delete photo {}", key, e);
            }
        });
    }

    private String move(String tmp) {
        HeadObjectResponse head;
        try {
            head = s3.headObject(b -> b.bucket(bucket).key(tmp));
        } catch (S3Exception e) {
            if (e.statusCode() == 404) throw new PhotoInvalidException();
            throw e;
        }
        if (head.contentLength() <= 0 || head.contentLength() > MAX_SIZE) {
            throw new PhotoInvalidException();
        }
        String finalKey = FOLDER + tmp.substring(TMP.length());
        s3.copyObject(b -> b
            .sourceBucket(bucket).sourceKey(tmp)
            .destinationBucket(bucket).destinationKey(finalKey));
        return finalKey;
    }
}
