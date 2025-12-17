package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatUserBlock {
    Long blockerId;
    Long blockedId;
    Instant createdAt;
}
