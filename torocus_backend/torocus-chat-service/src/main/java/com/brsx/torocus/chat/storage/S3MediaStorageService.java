package com.brsx.torocus.chat.storage;

import com.brsx.torocus.chat.config.MediaStorageProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.net.URI;
import java.time.Duration;

@Slf4j
@Service
public class S3MediaStorageService implements MediaStorageService {

    @Resource(name = "mediaStorageProperties")
    private MediaStorageProperties properties;

    private S3Presigner presigner;

    @PostConstruct
    public void init() {
        S3Presigner.Builder builder = S3Presigner.builder()
                .region(properties.getRegion() != null ? Region.of(properties.getRegion()) : Region.AWS_GLOBAL)
                .credentialsProvider(DefaultCredentialsProvider.create());
        if (properties.getEndpoint() != null) {
            builder.endpointOverride(URI.create(properties.getEndpoint()));
        }
        presigner = builder.build();
    }

    @PreDestroy
    public void close() {
        if (presigner != null) {
            presigner.close();
        }
    }

    @Override
    public Mono<String> generateUploadUrl(String objectKey, String contentType, long contentLength) {
        return Mono.fromCallable(() -> {
            try {
                PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                        .bucket(properties.getBucket())
                        .key(objectKey)
                        .contentType(contentType)
                        .contentLength(contentLength)
                        .build();
                PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofSeconds(properties.getPresignTtlSeconds()))
                        .putObjectRequest(putObjectRequest)
                        .build();
                PresignedPutObjectRequest presigned = presigner.presignPutObject(presignRequest);
                return presigned.url().toString();
            } catch (S3Exception ex) {
                log.error("Failed to presign upload URL for key {}", objectKey, ex);
                throw ex;
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<String> generateDownloadUrl(String objectKey) {
        return Mono.fromCallable(() -> {
            try {
                GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                        .bucket(properties.getBucket())
                        .key(objectKey)
                        .build();
                GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofSeconds(properties.getPresignTtlSeconds()))
                        .getObjectRequest(getObjectRequest)
                        .build();
                PresignedGetObjectRequest presigned = presigner.presignGetObject(presignRequest);
                return presigned.url().toString();
            } catch (S3Exception ex) {
                log.error("Failed to presign download URL for key {}", objectKey, ex);
                throw ex;
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
