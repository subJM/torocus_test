package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.domain.ChatMediaAsset;
import com.brsx.torocus.chat.repository.ChatMediaRepository;
import com.brsx.torocus.chat.repository.ChatMemberRepository;
import com.brsx.torocus.chat.storage.MediaStorageService;
import com.brsx.torocus.chat.config.MediaStorageProperties;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMediaService {

    private final ChatMediaRepository mediaRepository;
    private final ChatMemberRepository memberRepository;
    private final MediaStorageService mediaStorageService;
    private final MediaStorageProperties mediaStorageProperties;

    public Mono<PresignResponse> requestUpload(Long requesterId, Long conversationId, PresignRequest request) {
        validateUploadRequest(conversationId, requesterId, request);
        String objectKey = buildObjectKey(conversationId, requesterId, request);
        long maxTtl = mediaStorageProperties.getPresignTtlSeconds();
        long expireSeconds = request.expireSeconds() > 0 ? Math.min(request.expireSeconds(), maxTtl) : maxTtl;
        ChatMediaAsset asset = ChatMediaAsset.builder()
                .uploaderId(requesterId)
                .conversationId(conversationId)
                .mediaType(request.mediaType().toUpperCase(Locale.ROOT))
                .fileName(request.fileName())
                .contentType(request.contentType())
                .sizeBytes(request.sizeBytes())
                .storageKey(objectKey)
                .status("PENDING")
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(expireSeconds))
                .build();

        return Mono.fromCallable(() -> mediaRepository.insert(asset))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(id -> mediaStorageService.generateUploadUrl(objectKey, request.contentType(), request.sizeBytes())
                        .map(url -> new PresignResponse(id, url)));
    }

    public Mono<Void> markUploaded(Long requesterId, Long assetId, CompleteUploadRequest request) {
        return Mono.fromCallable(() -> mediaRepository.findById(assetId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalAsset -> optionalAsset.map(Mono::just).orElseGet(() -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "MEDIA_NOT_FOUND"))))
                .flatMap(asset -> {
                    if (!asset.getUploaderId().equals(requesterId)) {
                        return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_MEDIA_OWNER"));
                    }
                    if (asset.getExpiresAt() != null && Instant.now().isAfter(asset.getExpiresAt())) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "UPLOAD_EXPIRED"));
                    }
                    String checksum = request.checksumSha256();
                    if (!StringUtils.hasText(checksum)) {
                        checksum = DigestUtils.sha256Hex((asset.getStorageKey() + Instant.now()).getBytes(StandardCharsets.UTF_8));
                    }
                    mediaRepository.updateStatus(assetId, "UPLOADED", request.messageId(), checksum);
                    return Mono.empty();
                });
    }

    public Mono<String> getDownloadUrl(Long requesterId, Long assetId) {
        return Mono.fromCallable(() -> mediaRepository.findById(assetId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(optionalAsset -> optionalAsset.map(Mono::just).orElseGet(() -> Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "MEDIA_NOT_FOUND"))))
                .flatMap(asset -> {
                    if (asset.getConversationId() != null && !memberRepository.isMember(asset.getConversationId(), requesterId)) {
                        return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION"));
                    }
                    return mediaStorageService.generateDownloadUrl(asset.getStorageKey());
                });
    }

    private void validateUploadRequest(Long conversationId, Long requesterId, PresignRequest request) {
        if (!memberRepository.isMember(conversationId, requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION");
        }
        if (!StringUtils.hasText(request.mediaType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MEDIA_TYPE_REQUIRED");
        }
        if (request.sizeBytes() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_SIZE");
        }
        if (request.sizeBytes() > mediaStorageProperties.getMaxSizeBytes()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "FILE_TOO_LARGE");
        }
        if (!isAllowedContentType(request.contentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CONTENT_TYPE_NOT_ALLOWED");
        }
    }

    private String buildObjectKey(Long conversationId, Long requesterId, PresignRequest request) {
        String fileExtension = resolveExtension(request);
        String uuid = UUID.randomUUID().toString();
        return "chat/" + conversationId + "/" + requesterId + "/" + uuid + (StringUtils.hasText(fileExtension) ? "." + fileExtension : "");
    }

    private String resolveExtension(PresignRequest request) {
        if (StringUtils.hasText(request.fileName())) {
            String ext = FilenameUtils.getExtension(request.fileName());
            if (StringUtils.hasText(ext)) {
                return ext;
            }
        }
        if (StringUtils.hasText(request.defaultExtension())) {
            return request.defaultExtension();
        }
        if (!StringUtils.hasText(request.contentType())) {
            return null;
        }
        String contentType = request.contentType().toLowerCase(Locale.ROOT);
        if (contentType.contains("png")) {
            return "png";
        }
        if (contentType.contains("jpeg") || contentType.contains("jpg")) {
            return "jpg";
        }
        if (contentType.contains("gif")) {
            return "gif";
        }
        if (contentType.contains("mp4")) {
            return "mp4";
        }
        if (contentType.contains("pdf")) {
            return "pdf";
        }
        return null;
    }

    private boolean isAllowedContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return false;
        }
        var allowed = mediaStorageProperties.getAllowedContentTypes();
        if (allowed == null || allowed.isEmpty()) {
            return true;
        }
        return allowed.stream().anyMatch(type -> contentType.equalsIgnoreCase(type));
    }

    public record PresignRequest(String mediaType, String fileName, String contentType, long sizeBytes, int expireSeconds, String defaultExtension) {}

    public record PresignResponse(Long assetId, String uploadUrl) {}

    public record CompleteUploadRequest(Long messageId, String checksumSha256) {}
}
