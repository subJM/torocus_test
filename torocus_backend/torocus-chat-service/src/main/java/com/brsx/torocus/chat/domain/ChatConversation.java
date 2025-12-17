package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatConversation {
    Long id;
    String type; // DIRECT, GROUP
    String title;
    String avatarUrl;
    Long createdBy;
    Instant createdAt;
    Instant updatedAt;
}
