package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatMessageStatus {
    Long messageId;
    Long userId;
    Instant deliveredAt;
    Instant readAt;
}
