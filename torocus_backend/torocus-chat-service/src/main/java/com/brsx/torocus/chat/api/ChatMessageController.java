package com.brsx.torocus.chat.api;

import com.brsx.torocus.chat.model.ChatEnvelope;
import com.brsx.torocus.chat.security.ChatAuthenticationService;
import com.brsx.torocus.chat.service.ChatMessageService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.Range;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;

@RestController
@RequestMapping("/chat/conversations/{conversationId}/messages")
@RequiredArgsConstructor
@Validated
public class ChatMessageController {

    private final ChatMessageService messageService;
    private final ChatAuthenticationService authenticationService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<Void> sendMessage(@PathVariable Long conversationId,
                                  @RequestBody @Validated SendMessageRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> {
                    ChatEnvelope envelope = ChatEnvelope.builder()
                            .conversationId(String.valueOf(conversationId))
                            .senderId(String.valueOf(principal.getUserId()))
                            .messageType(request.getMessageType())
                            .payload(request.getPayload())
                            .sentAt(Instant.now())
                            .build();
                    return messageService.sendMessage(envelope);
                });
    }

    @GetMapping
    public Flux<ChatEnvelope> history(@PathVariable Long conversationId,
                                      @RequestParam(value = "cursor", required = false) Long cursor,
                                      @RequestParam(value = "limit", defaultValue = "50") @Range(min = 1, max = 200) int limit) {
        return authenticationService.currentPrincipal()
                .flatMapMany(principal -> messageService.streamHistory(conversationId, principal.getUserId(), cursor, limit));
    }

    @GetMapping("/since")
    public Flux<ChatEnvelope> since(@PathVariable Long conversationId,
                                    @RequestParam(value = "after", required = false) Long after,
                                    @RequestParam(value = "limit", defaultValue = "200") @Range(min = 1, max = 500) int limit) {
        return authenticationService.currentPrincipal()
                .flatMapMany(principal -> messageService.streamNewMessages(conversationId, principal.getUserId(), after, limit));
    }

    @PostMapping("/{messageId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> markRead(@PathVariable Long conversationId,
                               @PathVariable Long messageId) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> messageService.markRead(conversationId, messageId, principal.getUserId()));
    }

    @Data
    public static class SendMessageRequest {
        @NotBlank
        private String messageType;
        @NotNull
        private Object payload;
    }
}
