package com.brsx.torocus.chat.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatEnvelope {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.findAndRegisterModules();
    }

    private String messageId;
    private String conversationId;
    private String senderId;
    private String gatewaySessionId;
    private String messageType;
    private Object payload;
    private Instant sentAt;
    private Instant deliveredAt;

    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize ChatEnvelope", e);
        }
    }

    public static ChatEnvelope fromJson(String json) {
        try {
            return MAPPER.readValue(json, ChatEnvelope.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to deserialize ChatEnvelope", e);
        }
    }
}
