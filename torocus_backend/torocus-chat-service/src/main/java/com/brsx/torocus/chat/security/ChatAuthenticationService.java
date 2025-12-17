package com.brsx.torocus.chat.security;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.resource.AppSessionResource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class ChatAuthenticationService {

    public static final String PRINCIPAL_CONTEXT_KEY = ChatPrincipal.class.getName();
    public static final String PRINCIPAL_ATTRIBUTE = ChatPrincipal.class.getName() + ".ATTR";

    public Optional<ChatPrincipal> authenticate(String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            return Optional.empty();
        }
        if (!AppSessionResource.isActiveSession(sessionId)) {
            log.warn("Inactive sessionId={}", sessionId);
            return Optional.empty();
        }
        Map<String, Object> userInfo = AppSessionResource.getUserInfo(sessionId);
        if (userInfo == null) {
            log.warn("No user info bound to sessionId={}", sessionId);
            return Optional.empty();
        }
        Object userIdObj = userInfo.get("userId");
        if (userIdObj == null) {
            log.warn("sessionId={} missing userId field", sessionId);
            return Optional.empty();
        }
        Long userId = toLong(userIdObj);
        if (userId == null) {
            log.warn("sessionId={} has invalid userId={}", sessionId, userIdObj);
            return Optional.empty();
        }
        Map<String, Object> attributes = new HashMap<>(userInfo);
        attributes.put(CommonConstants.GLOBAL_SESSION_ID, sessionId);
        ChatPrincipal principal = ChatPrincipal.builder()
                .userId(userId)
                .sessionId(sessionId)
                .attributes(attributes)
                .build();
        return Optional.of(principal);
    }

    public Mono<ChatPrincipal> currentPrincipal() {
        return Mono.deferContextual(ctx -> {
            if (!ctx.hasKey(PRINCIPAL_CONTEXT_KEY)) {
                return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "AUTH_CONTEXT_MISSING"));
            }
            return Mono.just((ChatPrincipal) ctx.get(PRINCIPAL_CONTEXT_KEY));
        });
    }

    public Optional<ChatPrincipal> fromAttribute(Map<String, Object> attributes) {
        Object principal = attributes.get(PRINCIPAL_ATTRIBUTE);
        if (principal instanceof ChatPrincipal) {
            return Optional.of((ChatPrincipal) principal);
        }
        return Optional.empty();
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(Objects.toString(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
