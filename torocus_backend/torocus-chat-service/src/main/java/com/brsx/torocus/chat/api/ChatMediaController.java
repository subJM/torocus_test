package com.brsx.torocus.chat.api;

import com.brsx.torocus.chat.security.ChatAuthenticationService;
import com.brsx.torocus.chat.service.ChatMediaService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.Range;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/chat/media")
@RequiredArgsConstructor
@Validated
public class ChatMediaController {

    private final ChatAuthenticationService authenticationService;
    private final ChatMediaService mediaService;

    @PostMapping("/conversations/{conversationId}/presign")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ChatMediaService.PresignResponse> presign(@PathVariable Long conversationId,
                                                          @RequestBody @Validated PresignRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> mediaService.requestUpload(principal.getUserId(), conversationId,
                        new ChatMediaService.PresignRequest(
                                request.getMediaType(),
                                request.getFileName(),
                                request.getContentType(),
                                request.getSizeBytes(),
                                request.getExpireSeconds(),
                                request.getDefaultExtension()
                        )));
    }

    @PostMapping("/{assetId}/complete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> complete(@PathVariable Long assetId,
                               @RequestBody CompleteRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> mediaService.markUploaded(principal.getUserId(), assetId,
                        new ChatMediaService.CompleteUploadRequest(request.getMessageId(), request.getChecksumSha256())));
    }

    @GetMapping("/{assetId}/download")
    public Mono<String> download(@PathVariable Long assetId) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> mediaService.getDownloadUrl(principal.getUserId(), assetId));
    }

    @Data
    public static class PresignRequest {
        @NotBlank
        private String mediaType;
        @NotNull
        private Long sizeBytes;
        @NotBlank
        private String contentType;
        private String fileName;
        @Range(min = 60, max = 3600)
        private int expireSeconds = 600;
        private String defaultExtension;
    }

    @Data
    public static class CompleteRequest {
        @NotNull
        private Long messageId;
        private String checksumSha256;
    }
}
