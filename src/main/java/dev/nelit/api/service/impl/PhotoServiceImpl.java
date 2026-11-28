package dev.nelit.api.service.impl;

import dev.nelit.api.converter.ConvertedImage;
import dev.nelit.api.converter.ImageConverter;
import dev.nelit.api.exception.photo.PhotoInvalidException;
import dev.nelit.api.service.PhotoService;
import dev.nelit.api.storage.PhotoStorage;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private static final String FOLDER = "leads/";

    private final ImageConverter converter;
    private final PhotoStorage storage;

    // инициализированное final-поле Lombok в конструктор не включает
    private final ExecutorService executor =
        Executors.newFixedThreadPool(Math.max(4, Runtime.getRuntime().availableProcessors()));

    @PreDestroy
    void shutdown() {
        executor.shutdown();
    }

    @Override
    public List<String> upload(List<MultipartFile> files) {
        List<CompletableFuture<String>> futures = files.stream()
            .map(file -> CompletableFuture.supplyAsync(() -> process(file), executor))
            .toList();

        try {
            // allOf завершается только когда закончились ВСЕ задачи
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        } catch (CompletionException e) {
            List<String> done = futures.stream()
                .filter(f -> f.isDone() && !f.isCompletedExceptionally())
                .map(CompletableFuture::join)
                .toList();
            delete(done);
            if (e.getCause() instanceof RuntimeException re) throw re;
            throw e;
        }

        return futures.stream().map(CompletableFuture::join).toList();
    }

    private String process(MultipartFile file) {
        ConvertedImage image = convert(file);
        String key = FOLDER + UUID.randomUUID() + "." + image.extension();
        storage.put(key, image.data(), image.mime());
        return key;
    }

    @Override
    public void delete(List<String> keys) {
        keys.forEach(key -> {
            try {
                storage.delete(key);
            } catch (RuntimeException e) {
                log.warn("Failed to delete photo {}", key, e);
            }
        });
    }

    private ConvertedImage convert(MultipartFile file) {
        try {
            return converter.convert(file.getBytes());
        } catch (IOException e) {
            throw new PhotoInvalidException();
        }
    }
}
