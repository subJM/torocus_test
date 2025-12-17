package com.brsx.torocus.chat.service;

import com.brsx.torocus.chat.model.ChatEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatMessageListener {

    private final ChatMessageDispatcher dispatcher;
    private final ChatMessageService messageService;

    @KafkaListener(topics = ChatMessageDispatcher.CHAT_TOPIC, groupId = "torocus-chat-service")
    public void onMessage(ConsumerRecord<String, String> record) {
        String payload = record.value();
        try {
            ChatEnvelope envelope = dispatcher.deserialize(payload);
            dispatcher.fanOut(envelope);
            messageService.persistFromKafka(envelope, record.offset());
        } catch (Exception ex) {
            log.error("Failed to handle Kafka payload {}", payload, ex);
        }
    }
}
