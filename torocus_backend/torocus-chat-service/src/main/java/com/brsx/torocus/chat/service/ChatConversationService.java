package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.domain.ChatConversation;
import com.brsx.torocus.chat.domain.ChatConversationMember;
import com.brsx.torocus.chat.domain.ChatConversationSummary;
import com.brsx.torocus.chat.repository.ChatConversationRepository;
import com.brsx.torocus.chat.repository.ChatMemberRepository;
import com.brsx.torocus.chat.repository.ChatBlockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ChatConversationService {

    private static final String ROLE_ADMIN = "ADMIN";

    private final ChatConversationRepository conversationRepository;
    private final ChatMemberRepository memberRepository;
    private final ChatBlockRepository blockRepository;

    public Mono<Long> createConversation(Long creatorId, ChatConversation conversation, List<Long> memberIds) {
        return Mono.fromCallable(() -> {
            List<Long> sanitizedMembers = memberIds.stream()
                    .filter(id -> !id.equals(creatorId))
                    .distinct()
                    .toList();
            if (sanitizedMembers.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CONVERSATION_MEMBER_REQUIRED");
            }
            if ("DIRECT".equalsIgnoreCase(conversation.getType()) && sanitizedMembers.size() != 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "DIRECT_CONVERSATION_REQUIRES_ONE_MEMBER");
            }
            sanitizedMembers.forEach(memberId -> {
                if (blockRepository.isBlockedBetween(creatorId, memberId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "BLOCKED_RELATIONSHIP");
                }
            });
            Instant now = Instant.now();
            ChatConversation entity = ChatConversation.builder()
                    .type(conversation.getType())
                    .title(conversation.getTitle())
                    .avatarUrl(conversation.getAvatarUrl())
                    .createdBy(creatorId)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            Long conversationId = conversationRepository.create(entity);
            memberRepository.addMember(ChatConversationMember.builder()
                    .conversationId(conversationId)
                    .userId(creatorId)
                    .role(ROLE_ADMIN)
                    .joinedAt(now)
                    .build());
            sanitizedMembers.forEach(memberId -> memberRepository.addMember(ChatConversationMember.builder()
                    .conversationId(conversationId)
                    .userId(memberId)
                    .role("MEMBER")
                    .joinedAt(now)
                    .build()));
            return conversationId;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public Flux<ChatConversation> listConversations(Long userId) {
        return Mono.fromCallable(() -> conversationRepository.findByUser(userId))
                .flatMapMany(Flux::fromIterable)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Flux<ChatConversationSummary> listSummaries(Long userId) {
        return Mono.fromCallable(() -> conversationRepository.findSummariesByUser(userId))
                .flatMapMany(Flux::fromIterable)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> addMembers(Long actorId, Long conversationId, List<Long> memberIds) {
        return Mono.fromRunnable(() -> {
            ChatConversation conversation = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CONVERSATION_NOT_FOUND"));
            if ("DIRECT".equalsIgnoreCase(conversation.getType())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "DIRECT_CONVERSATION_CANNOT_ADD_MEMBERS");
            }
            ChatConversationMember actor = requireMembership(conversationId, actorId);
            if (!ROLE_ADMIN.equalsIgnoreCase(actor.getRole())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "INSUFFICIENT_PRIVILEGE");
            }
            Instant now = Instant.now();
            memberIds.stream().distinct().forEach(memberId -> {
                if (blockRepository.isBlockedBetween(actorId, memberId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "BLOCKED_RELATIONSHIP");
                }
                memberRepository.addMember(ChatConversationMember.builder()
                        .conversationId(conversationId)
                        .userId(memberId)
                        .role("MEMBER")
                        .joinedAt(now)
                        .build());
            });
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    public Mono<Void> removeMember(Long actorId, Long conversationId, Long memberId) {
        return Mono.fromRunnable(() -> {
            ChatConversationMember actor = requireMembership(conversationId, actorId);
            if (!actorId.equals(memberId) && !ROLE_ADMIN.equalsIgnoreCase(actor.getRole())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "INSUFFICIENT_PRIVILEGE");
            }
            memberRepository.removeMember(conversationId, memberId);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    private ChatConversationMember requireMembership(Long conversationId, Long userId) {
        Optional<ChatConversationMember> membership = memberRepository.findMembership(conversationId, userId);
        if (membership.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION");
        }
        return membership.get();
    }
}
