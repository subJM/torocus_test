package com.brsx.torocus.chat.domain;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ChatMediaAsset {
    Long id;
    Long uploaderId;
    Long conversationId;
    Long messageId;
    String mediaType;
    String fileName;
    String contentType;
    Long sizeBytes;
    String storageKey;
    String checksumSha256;
    String status;
    Instant createdAt;
    Instant expiresAt;
}
