package com.brsx.torocus.chat.session;

import com.brsx.torocus.chat.model.ChatEnvelope;
import com.brsx.torocus.chat.security.ChatAuthenticationService;
import com.brsx.torocus.chat.security.ChatPrincipal;
import com.brsx.torocus.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.socket.WebSocketSession;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.net.URI;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSessionRegistry {

    private final Map<String, Sinks.Many<String>> sessionSinks = new ConcurrentHashMap<>();
    private final Map<String, ChatPrincipal> sessionPrincipals = new ConcurrentHashMap<>();
    private final ChatAuthenticationService authenticationService;

    public Optional<ChatPrincipal> register(WebSocketSession session) {
        Optional<ChatPrincipal> principalOpt = resolvePrincipal(session);
        if (principalOpt.isEmpty()) {
            log.warn("Rejecting WebSocket session {} due to missing/invalid sessionId", session.getId());
            return Optional.empty();
        }
        ChatPrincipal principal = principalOpt.get();
        sessionSinks.computeIfAbsent(session.getId(), id -> Sinks.many().multicast().onBackpressureBuffer());
        sessionPrincipals.put(session.getId(), principal);
        log.info("Accepted WebSocket session {}, userId={}", session.getId(), principal.getUserId());
        return principalOpt;
    }

    public void unregister(WebSocketSession session) {
        Sinks.Many<String> sink = sessionSinks.remove(session.getId());
        if (sink != null) {
            sink.tryEmitComplete();
        }
        sessionPrincipals.remove(session.getId());
        log.info("Closed WebSocket session {}", session.getId());
    }

    public Flux<String> outboundFlux(WebSocketSession session) {
        return sessionSinks
                .computeIfAbsent(session.getId(), id -> Sinks.many().multicast().onBackpressureBuffer())
                .asFlux()
                .onErrorResume(ex -> {
                    log.error("Error emitting outbound message for session {}", session.getId(), ex);
                    return Flux.empty();
                });
    }

    public void broadcast(String userId, ChatEnvelope envelope) {
        sessionPrincipals.entrySet().stream()
                .filter(entry -> userId.equals(entry.getValue().getUserId().toString()))
                .map(Map.Entry::getKey)
                .forEach(sessionId -> send(sessionId, envelope));
    }

    public void sendToUser(String userId, ChatEnvelope envelope) {
        broadcast(userId, envelope);
    }

    public void sendError(WebSocketSession session, String code, String message) {
        Sinks.Many<String> sink = sessionSinks.get(session.getId());
        if (sink != null) {
            sink.tryEmitNext("{\"type\":\"error\",\"code\":\"" + code + "\",\"message\":\"" + message + "\"}");
        }
    }

    public Optional<String> resolveUserId(WebSocketSession session, ChatEnvelope envelope) {
        ChatPrincipal principal = sessionPrincipals.get(session.getId());
        if (principal != null) {
            return Optional.of(principal.getUserId().toString());
        }
        Optional<String> fromEnvelope = Optional.ofNullable(envelope.getSenderId());
        fromEnvelope.ifPresent(id -> {
            try {
                long userId = Long.parseLong(id);
                sessionPrincipals.putIfAbsent(session.getId(), ChatPrincipal.builder()
                        .userId(userId)
                        .sessionId(resolveSessionId(session).orElse(null))
                        .attributes(Map.of())
                        .build());
            } catch (NumberFormatException ignored) {
                log.warn("Invalid senderId {} on session {}", id, session.getId());
            }
        });
        return fromEnvelope;
    }

    private void send(String sessionId, ChatEnvelope envelope) {
        Sinks.Many<String> sink = sessionSinks.get(sessionId);
        if (sink != null) {
            sink.tryEmitNext(envelope.toJson());
        }
    }

    private Optional<ChatPrincipal> resolvePrincipal(WebSocketSession session) {
        Optional<String> sessionId = resolveSessionId(session);
        return sessionId.flatMap(authenticationService::authenticate);
    }

    private Optional<String> resolveSessionId(WebSocketSession session) {
        HttpHeaders headers = session.getHandshakeInfo().getHeaders();
        String fromHeader = headers.getFirst(CommonConstants.GLOBAL_SESSION_ID);
        if (StringUtils.hasText(fromHeader)) {
            return Optional.of(fromHeader);
        }
        URI uri = session.getHandshakeInfo().getUri();
        if (uri != null) {
            MultiValueMap<String, String> params = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
            String fromQuery = params.getFirst(CommonConstants.GLOBAL_SESSION_ID);
            if (StringUtils.hasText(fromQuery)) {
                return Optional.of(fromQuery);
            }
        }
        return Optional.empty();
    }
}
