package com.brsx.torocus.chat.api;

import com.brsx.torocus.chat.security.ChatAuthenticationService;
import com.brsx.torocus.chat.service.ChatModerationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/chat/moderation")
@RequiredArgsConstructor
@Validated
public class ChatModerationController {

    private final ChatAuthenticationService authenticationService;
    private final ChatModerationService moderationService;

    @PostMapping("/report")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Long> report(@RequestBody @Validated ReportRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> moderationService.reportMessage(
                        principal.getUserId(),
                        request.getConversationId(),
                        request.getMessageId(),
                        request.getReason(),
                        request.getEvidence()
                ));
    }

    @PostMapping("/block")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> block(@RequestBody @Validated BlockRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> moderationService.blockUser(principal.getUserId(), request.getBlockedUserId()));
    }

    @DeleteMapping("/block/{blockedUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> unblock(@PathVariable Long blockedUserId) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> moderationService.unblockUser(principal.getUserId(), blockedUserId));
    }

    @PostMapping("/conversations/{conversationId}/kick")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> kick(@PathVariable Long conversationId,
                           @RequestBody @Validated KickRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> moderationService.kickMember(principal.getUserId(), conversationId, request.getTargetUserId()));
    }

    @Data
    public static class ReportRequest {
        @NotNull
        private Long conversationId;
        @NotNull
        private Long messageId;
        @NotBlank
        private String reason;
        private String evidence;
    }

    @Data
    public static class BlockRequest {
        @NotNull
        private Long blockedUserId;
    }

    @Data
    public static class KickRequest {
        @NotNull
        private Long targetUserId;
    }
}
