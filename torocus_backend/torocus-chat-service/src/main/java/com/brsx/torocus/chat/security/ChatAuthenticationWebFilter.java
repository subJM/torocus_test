package com.brsx.torocus.chat.security;

import com.brsx.torocus.common.constant.CommonConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChatAuthenticationWebFilter implements WebFilter {

    private final ChatAuthenticationService authenticationService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        if (!requiresAuthentication(path) || isPreflight(exchange)) {
            return chain.filter(exchange);
        }

        String sessionId = resolveSessionId(exchange.getRequest());
        if (!StringUtils.hasText(sessionId)) {
            return unauthorized(exchange, "SESSION_REQUIRED");
        }

        Optional<ChatPrincipal> principalOpt = authenticationService.authenticate(sessionId);
        if (principalOpt.isEmpty()) {
            return unauthorized(exchange, "SESSION_INVALID");
        }

        ChatPrincipal principal = principalOpt.get();
        exchange.getAttributes().put(ChatAuthenticationService.PRINCIPAL_ATTRIBUTE, principal);
        return chain.filter(exchange)
                .contextWrite(ctx -> ctx.put(ChatAuthenticationService.PRINCIPAL_CONTEXT_KEY, principal));
    }

    private boolean requiresAuthentication(String path) {
        if (!StringUtils.hasText(path)) {
            return false;
        }
        if (path.startsWith("/actuator")) {
            return false;
        }
        return path.startsWith("/chat/") || path.startsWith("/ws/chat");
    }

    private boolean isPreflight(ServerWebExchange exchange) {
        return exchange.getRequest().getMethod() != null && exchange.getRequest().getMethod().name().equalsIgnoreCase("OPTIONS");
    }

    private String resolveSessionId(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(CommonConstants.GLOBAL_SESSION_ID);
        if (StringUtils.hasText(header)) {
            return header;
        }
        header = request.getHeaders().getFirst(CommonConstants.GLOBAL_SESSION_ID.toLowerCase());
        if (StringUtils.hasText(header)) {
            return header;
        }
        MultiValueMap<String, String> queryParams = request.getQueryParams();
        String param = queryParams.getFirst(CommonConstants.GLOBAL_SESSION_ID);
        if (StringUtils.hasText(param)) {
            return param;
        }
        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String code) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":\"" + code + "\",\"message\":\"UNAUTHORIZED\"}";
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
}
