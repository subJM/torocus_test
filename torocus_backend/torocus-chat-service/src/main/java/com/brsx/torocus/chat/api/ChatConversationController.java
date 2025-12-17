package com.brsx.torocus.chat.api;

import com.brsx.torocus.chat.domain.ChatConversation;
import com.brsx.torocus.chat.domain.ChatConversationSummary;
import com.brsx.torocus.chat.security.ChatAuthenticationService;
import com.brsx.torocus.chat.service.ChatConversationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

@RestController
@RequestMapping("/chat/conversations")
@RequiredArgsConstructor
@Validated
public class ChatConversationController {

    private final ChatConversationService conversationService;
    private final ChatAuthenticationService authenticationService;

    @GetMapping
    public Flux<ChatConversation> list() {
        return authenticationService.currentPrincipal()
                .flatMapMany(principal -> conversationService.listConversations(principal.getUserId()));
    }

    @GetMapping("/summary")
    public Flux<ChatConversationSummary> summary() {
        return authenticationService.currentPrincipal()
                .flatMapMany(principal -> conversationService.listSummaries(principal.getUserId()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Long> create(@RequestBody @Validated CreateConversationRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> {
                    ChatConversation conversation = ChatConversation.builder()
                            .type(request.getType())
                            .title(request.getTitle())
                            .avatarUrl(request.getAvatarUrl())
                            .build();
                    return conversationService.createConversation(principal.getUserId(), conversation, request.getMemberIds());
                });
    }

    @PostMapping("/{conversationId}/members")
    public Mono<Void> addMembers(@PathVariable Long conversationId,
                                 @RequestBody @Validated AddMembersRequest request) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> conversationService.addMembers(principal.getUserId(), conversationId, request.getMemberIds()));
    }

    @DeleteMapping("/{conversationId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> removeMember(@PathVariable Long conversationId, @PathVariable Long userId) {
        return authenticationService.currentPrincipal()
                .flatMap(principal -> conversationService.removeMember(principal.getUserId(), conversationId, userId));
    }

    @Data
    public static class CreateConversationRequest {
        @NotBlank
        @Pattern(regexp = "DIRECT|GROUP", message = "type must be DIRECT or GROUP")
        private String type;
        @NotBlank
        private String title;
        private String avatarUrl;
        @NotEmpty
        private List<@NotNull Long> memberIds;
    }

    @Data
    public static class AddMembersRequest {
        @NotEmpty
        private List<@NotNull Long> memberIds;
    }
}
