package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.domain.ChatConversationMember;
import com.brsx.torocus.chat.domain.ChatMessage;
import com.brsx.torocus.chat.domain.ChatMessageReport;
import com.brsx.torocus.chat.repository.ChatBlockRepository;
import com.brsx.torocus.chat.repository.ChatMemberRepository;
import com.brsx.torocus.chat.repository.ChatMessageRepository;
import com.brsx.torocus.chat.repository.ChatReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatModerationService {

    private final ChatReportRepository reportRepository;
    private final ChatBlockRepository blockRepository;
    private final ChatConversationService conversationService;
    private final ChatMemberRepository memberRepository;
    private final ChatMessageRepository messageRepository;

    public Mono<Long> reportMessage(Long reporterId, Long conversationId, Long messageId, String reason, String evidence) {
        if (!StringUtils.hasText(reason)) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "REPORT_REASON_REQUIRED"));
        }
        return Mono.fromCallable(() -> memberRepository.isMember(conversationId, reporterId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(isMember -> {
                    if (!isMember) {
                        return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION"));
                    }
                    Optional<ChatMessage> messageOptional = messageRepository.findById(messageId);
                    if (messageOptional.isEmpty()) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "MESSAGE_NOT_FOUND"));
                    }
                    ChatMessage message = messageOptional.get();
                    if (!message.getConversationId().equals(conversationId)) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "MESSAGE_CONVERSATION_MISMATCH"));
                    }
                    ChatMessageReport report = ChatMessageReport.builder()
                            .conversationId(conversationId)
                            .messageId(messageId)
                            .reporterId(reporterId)
                            .accusedUserId(message.getSenderId())
                            .reason(reason)
                            .evidence(evidence)
                            .status("PENDING")
                            .createdAt(Instant.now())
                            .build();
                    return Mono.fromCallable(() -> reportRepository.insert(report))
                            .subscribeOn(Schedulers.boundedElastic());
                });
    }

    public Mono<Void> blockUser(Long blockerId, Long blockedId) {
        if (blockerId.equals(blockedId)) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "CANNOT_BLOCK_SELF"));
        }
        return Mono.fromRunnable(() -> blockRepository.block(blockerId, blockedId))
                .subscribeOn(Schedulers.boundedElastic()).then();
    }

    public Mono<Void> unblockUser(Long blockerId, Long blockedId) {
        return Mono.fromRunnable(() -> blockRepository.unblock(blockerId, blockedId))
                .subscribeOn(Schedulers.boundedElastic()).then();
    }

    public Mono<Void> kickMember(Long actorId, Long conversationId, Long targetUserId) {
        if (actorId.equals(targetUserId)) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "CANNOT_KICK_SELF"));
        }
        return conversationService.removeMember(actorId, conversationId, targetUserId);
    }

    public boolean isBlockedBetween(Long userA, Long userB) {
        return blockRepository.isBlockedBetween(userA, userB);
    }

    public void ensureCanMessage(Long senderId, Long recipientId) {
        if (isBlockedBetween(senderId, recipientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "BLOCKED_COMMUNICATION");
        }
    }
}
