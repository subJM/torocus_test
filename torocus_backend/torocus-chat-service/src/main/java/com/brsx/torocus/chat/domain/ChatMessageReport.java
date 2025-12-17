package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatMessageReport {
    Long id;
    Long conversationId;
    Long messageId;
    Long reporterId;
    Long accusedUserId;
    String reason;
    String evidence;
    String status;
    Instant createdAt;
    Instant handledAt;
    Long handledBy;
    String resolution;
}
