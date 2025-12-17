package com.brsx.torocus.chat.security;

import lombok.Builder;
import lombok.Value;

import java.util.Collections;
import java.util.Map;

@Value
@Builder
public class ChatPrincipal {
    Long userId;
    String sessionId;
    Map<String, Object> attributes;

    public Map<String, Object> getAttributes() {
        return attributes == null ? Collections.emptyMap() : Collections.unmodifiableMap(attributes);
    }
}
