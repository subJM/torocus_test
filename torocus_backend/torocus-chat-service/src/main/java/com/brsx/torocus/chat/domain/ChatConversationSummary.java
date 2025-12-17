package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatConversationSummary {
    Long conversationId;
    String type;
    String title;
    String avatarUrl;
    Instant updatedAt;
    Long lastMessageId;
    Long lastMessageSenderId;
    String lastMessageType;
    String lastMessagePreview;
    Instant lastMessageAt;
    int unreadCount;
}
