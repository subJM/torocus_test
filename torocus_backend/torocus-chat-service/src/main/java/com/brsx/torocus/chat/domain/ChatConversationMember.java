package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatConversationMember {
    Long conversationId;
    Long userId;
    String role; // MEMBER, ADMIN
    Instant joinedAt;
    Instant mutedUntil;
    Long lastReadMessageId;
}
