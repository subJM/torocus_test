package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.domain.ChatConversationMember;
import com.brsx.torocus.chat.model.ChatEnvelope;
import com.brsx.torocus.chat.repository.ChatMemberRepository;
import com.brsx.torocus.chat.session.ChatSessionRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatMessageDispatcher {

    public static final String CHAT_TOPIC = "torocus.chat.messages";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ChatSessionRegistry sessionRegistry;
    private final ChatMemberRepository memberRepository;

    public void publish(ChatEnvelope envelope) {
        kafkaTemplate.send(new ProducerRecord<>(CHAT_TOPIC, envelope.getConversationId(), envelope.toJson()))
                .addCallback(result -> {
                }, throwable -> log.error("Failed to publish chat message {}", envelope.getMessageId(), throwable));
    }

    public void fanOut(ChatEnvelope envelope) {
        Mono.fromCallable(() -> memberRepository.findMembers(Long.valueOf(envelope.getConversationId())))
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(members -> members.stream()
                        .map(ChatConversationMember::getUserId)
                        .forEach(userId -> sessionRegistry.sendToUser(String.valueOf(userId), envelope)),
                        ex -> log.error("Failed to broadcast envelope {}", envelope, ex));
    }

    public ChatEnvelope deserialize(String payload) {
        return ChatEnvelope.fromJson(payload);
    }
}
