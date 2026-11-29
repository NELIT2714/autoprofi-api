package dev.nelit.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
public class R2Config {

    private static URI endpoint(String accountId) {
        return URI.create("https://" + accountId + ".r2.cloudflarestorage.com");
    }

    private static StaticCredentialsProvider credentials(String accessKey, String secretKey) {
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
    }

    @Bean
    S3Client s3Client(
        @Value("${app.r2.account-id}") String accountId,
        @Value("${app.r2.access-key}") String accessKey,
        @Value("${app.r2.secret-key}") String secretKey) {
        return S3Client.builder()
            .endpointOverride(endpoint(accountId))
            .region(Region.of("auto"))
            .credentialsProvider(credentials(accessKey, secretKey))
            .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
            .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
            .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
            .build();
    }

    @Bean
    S3Presigner s3Presigner(
        @Value("${app.r2.account-id}") String accountId,
        @Value("${app.r2.access-key}") String accessKey,
        @Value("${app.r2.secret-key}") String secretKey) {
        return S3Presigner.builder()
            .endpointOverride(endpoint(accountId))
            .region(Region.of("auto"))
            .credentialsProvider(credentials(accessKey, secretKey))
            .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
            .build();
    }
}