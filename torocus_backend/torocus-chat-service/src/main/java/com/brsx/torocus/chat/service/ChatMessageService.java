package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.domain.ChatConversationMember;
import com.brsx.torocus.chat.domain.ChatConversation;
import com.brsx.torocus.chat.domain.ChatMessage;
import com.brsx.torocus.chat.domain.ChatMessageStatus;
import com.brsx.torocus.chat.repository.ChatMediaRepository;
import com.brsx.torocus.chat.model.ChatEnvelope;
import com.brsx.torocus.chat.repository.ChatConversationRepository;
import com.brsx.torocus.chat.repository.ChatMemberRepository;
import com.brsx.torocus.chat.repository.ChatMessageRepository;
import com.brsx.torocus.chat.repository.ChatMessageStatusRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.JsonNode;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatConversationRepository conversationRepository;
    private final ChatMemberRepository memberRepository;
    private final ChatMessageStatusRepository statusRepository;
    private final ChatMessageDispatcher dispatcher;
    private final ChatModerationService moderationService;
    private final ChatMediaRepository mediaRepository;
    private final ObjectMapper mapper = JsonMapper.builder().findAndAddModules().build();

    public Mono<Void> sendMessage(ChatEnvelope envelope) {
        Long conversationId = Long.valueOf(envelope.getConversationId());
        Long senderId = Long.valueOf(envelope.getSenderId());
        return Mono.fromCallable(() -> memberRepository.isMember(conversationId, senderId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(isMember -> {
                    if (!isMember) {
                        return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "USER_NOT_IN_CONVERSATION"));
                    }
                    enforceBlockRules(conversationId, senderId);
                    return Mono.fromRunnable(() -> dispatcher.publish(envelope))
                            .subscribeOn(Schedulers.boundedElastic());
                })
                .then();
    }

    public Mono<List<ChatMessage>> loadHistory(Long conversationId, Long userId, Long cursor, int limit) {
        return Mono.fromCallable(() -> {
                    List<ChatMessage> messages = messageRepository.findByConversation(conversationId, cursor, limit);
                    java.util.Collections.reverse(messages);
                    if (!messages.isEmpty()) {
                        Long maxId = messages.get(messages.size() - 1).getId();
                        statusRepository.markDeliveredForConversation(conversationId, userId, maxId, Instant.now());
                    }
                    return messages;
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> markRead(Long conversationId, Long messageId, Long userId) {
        return Mono.fromCallable(() -> memberRepository.isMember(conversationId, userId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(isMember -> {
                    if (!isMember) {
                        return Mono.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION"));
                    }
                    return Mono.fromRunnable(() -> {
                        Instant now = Instant.now();
                        statusRepository.markRead(messageId, userId, now);
                        memberRepository.updateLastRead(conversationId, userId, messageId);
                    }).subscribeOn(Schedulers.boundedElastic());
                }).then();
    }

    public void persistFromKafka(ChatEnvelope envelope, long kafkaOffset) {
        try {
            JsonNode payloadNode = mapper.valueToTree(envelope.getPayload());
            String serializedPayload = mapper.writeValueAsString(payloadNode);
            Long conversationId = Long.parseLong(envelope.getConversationId());
            Long senderId = Long.parseLong(envelope.getSenderId());
            Instant createdAt = envelope.getSentAt() != null ? envelope.getSentAt() : Instant.now();
            String clientMessageId = resolveClientMessageId(envelope, kafkaOffset, serializedPayload);

            if (clientMessageId != null && messageRepository.existsByClientMessageId(clientMessageId)) {
                log.debug("Skipping duplicate message clientId={} conversation={} offset={}", clientMessageId, conversationId, kafkaOffset);
                return;
            }

            ChatMessage message = ChatMessage.builder()
                    .conversationId(conversationId)
                    .senderId(senderId)
                    .messageType(envelope.getMessageType())
                    .content(serializedPayload)
                    .mediaUri(null)
                    .kafkaOffset(kafkaOffset)
                    .clientMessageId(clientMessageId)
                    .createdAt(createdAt)
                    .build();
            Long messageId;
            try {
                messageId = messageRepository.insert(message);
            } catch (DuplicateKeyException duplicateKeyException) {
                log.debug("Concurrent duplicate detected for clientId={} conversation={} offset={}, skipping", clientMessageId, conversationId, kafkaOffset);
                return;
            }

            if (payloadNode != null && payloadNode.has("mediaAssetId")) {
                Long mediaAssetId = payloadNode.get("mediaAssetId").asLong();
                mediaRepository.updateStatus(mediaAssetId, "ATTACHED", messageId, null);
            }

            List<Long> members = memberRepository.findMembers(conversationId)
                    .stream().map(ChatConversationMember::getUserId).collect(Collectors.toList());
            List<ChatMessageStatus> statuses = members.stream()
                    .map(uid -> ChatMessageStatus.builder()
                            .messageId(messageId)
                            .userId(uid)
                            .deliveredAt(uid.equals(senderId) ? Instant.now() : null)
                            .readAt(uid.equals(senderId) ? Instant.now() : null)
                            .build())
                    .collect(Collectors.toList());
            statusRepository.upsertStatuses(statuses);
            conversationRepository.touch(conversationId, createdAt);
        } catch (Exception ex) {
            log.error("Failed to persist envelope {}", envelope, ex);
        }
    }

    public Flux<ChatEnvelope> streamHistory(Long conversationId, Long requesterId, Long cursor, int limit) {
        return Mono.fromCallable(() -> memberRepository.isMember(conversationId, requesterId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(isMember -> {
                    if (!isMember) {
                        return Flux.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION"));
                    }
                    return loadHistory(conversationId, requesterId, cursor, limit)
                            .flatMapMany(Flux::fromIterable)
                            .map(this::toEnvelope);
                });
    }

    public Flux<ChatEnvelope> streamNewMessages(Long conversationId, Long requesterId, Long afterId, int limit) {
        return Mono.fromCallable(() -> memberRepository.isMember(conversationId, requesterId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(isMember -> {
                    if (!isMember) {
                        return Flux.error(new ResponseStatusException(HttpStatus.FORBIDDEN, "NOT_IN_CONVERSATION"));
                    }
                    return Mono.fromCallable(() -> messageRepository.findSince(conversationId, afterId, limit))
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMapMany(messages -> {
                                if (!messages.isEmpty()) {
                                    Long maxId = messages.get(messages.size() - 1).getId();
                                    statusRepository.markDeliveredForConversation(conversationId, requesterId, maxId, Instant.now());
                                }
                                return Flux.fromIterable(messages);
                            })
                            .map(this::toEnvelope);
                });
    }

    private ChatEnvelope toEnvelope(ChatMessage message) {
        Object payload = message.getContent();
        try {
            if (payload instanceof String) {
                payload = mapper.readValue((String) payload, Object.class);
            }
        } catch (Exception ex) {
            log.warn("Failed to deserialize payload for message {}", message.getId(), ex);
        }
        return ChatEnvelope.builder()
                .messageId(String.valueOf(message.getId()))
                .conversationId(String.valueOf(message.getConversationId()))
                .senderId(String.valueOf(message.getSenderId()))
                .messageType(message.getMessageType())
                .payload(payload)
                .sentAt(message.getCreatedAt())
                .build();
    }

    private void enforceBlockRules(Long conversationId, Long senderId) {
        Optional<ChatConversation> conversationOpt = conversationRepository.findById(conversationId);
        ChatConversation conversation = conversationOpt.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CONVERSATION_NOT_FOUND"));
        if (!"DIRECT".equalsIgnoreCase(conversation.getType())) {
            return;
        }
        List<ChatConversationMember> members = memberRepository.findMembers(conversationId);
        Long otherUser = members.stream()
                .map(ChatConversationMember::getUserId)
                .filter(id -> !id.equals(senderId))
                .findFirst()
                .orElse(null);
        if (otherUser == null) {
            return;
        }
        moderationService.ensureCanMessage(senderId, otherUser);
    }

    private String resolveClientMessageId(ChatEnvelope envelope, long kafkaOffset, String serializedPayload) {
        String provided = envelope.getMessageId();
        if (provided != null && !provided.isBlank()) {
            return provided;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String seed = String.join("|",
                    Optional.ofNullable(envelope.getConversationId()).orElse(""),
                    Optional.ofNullable(envelope.getSenderId()).orElse(""),
                    Optional.ofNullable(envelope.getMessageType()).orElse(""),
                    serializedPayload != null ? serializedPayload : ""
            );
            byte[] hash = digest.digest(seed.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.warn("Unable to compute SHA-256 hash for message, falling back to kafka offset", e);
            return envelope.getConversationId() + ":" + kafkaOffset;
        }
    }
}
