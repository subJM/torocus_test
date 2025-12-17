package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatMessage {
    Long id;
    Long conversationId;
    Long senderId;
    String messageType;
    String content;
    String mediaUri;
    Long kafkaOffset;
    String clientMessageId;
    Instant createdAt;
}
