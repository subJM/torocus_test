package com.brsx.torocus.chat.ws;

import com.brsx.torocus.chat.model.ChatEnvelope;
import com.brsx.torocus.chat.security.ChatPrincipal;
import com.brsx.torocus.chat.service.ChatMessageDispatcher;
import com.brsx.torocus.chat.session.ChatSessionRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler implements WebSocketHandler {

    private final ChatSessionRegistry sessionRegistry;
    private final ChatMessageDispatcher dispatcher;

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        Optional<ChatPrincipal> principal = sessionRegistry.register(session);
        if (principal.isEmpty()) {
            log.warn("Closing WebSocket session {} due to unauthorized handshake", session.getId());
            return session.close(new CloseStatus(4401, "SESSION_INVALID"));
        }

        Flux<WebSocketMessage> outbound = sessionRegistry.outboundFlux(session)
                .map(session::textMessage);

        return session.receive()
                .map(WebSocketMessage::getPayloadAsText)
                .flatMap(payload -> handleInboundMessage(session, payload))
                .thenMany(outbound)
                .then()
                .doFinally(signalType -> sessionRegistry.unregister(session));
    }

    private Mono<Void> handleInboundMessage(WebSocketSession session, String payload) {
        return Mono.fromRunnable(() -> {
            try {
                ChatEnvelope envelope = dispatcher.deserialize(payload);
                if (envelope.getSentAt() == null) {
                    envelope.setSentAt(Instant.now());
                }
                envelope.setGatewaySessionId(session.getId());

                Optional<String> userId = sessionRegistry.resolveUserId(session, envelope);
                userId.ifPresent(envelope::setSenderId);

                dispatcher.publish(envelope);
            } catch (Exception ex) {
                log.error("Failed to process inbound message: {}", payload, ex);
                sessionRegistry.sendError(session, "INVALID_PAYLOAD", ex.getMessage());
            }
        });
    }
}
