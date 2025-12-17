package com.brsx.torocus.app.websoket;

import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.resource.WebSocketResource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;


@Component
public class AppHandShakeInterceptor implements HandshakeInterceptor {

	private Logger logger = LoggerFactory.getLogger(AppHandShakeInterceptor.class);

	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
			Map<String, Object> attributes) throws Exception {

        ServletServerHttpRequest servletServerHttpRequest = (ServletServerHttpRequest) request;
        // 1) 优先 querystring
        String sessionId = servletServerHttpRequest.getServletRequest().getParameter(WebSocketResource.SESSION_ID);
        // 2) 兼容 Header 携带（移动端更易注入 Header）
        if (StringUtils.isEmpty(sessionId)) {
            sessionId = servletServerHttpRequest.getServletRequest().getHeader(WebSocketResource.SESSION_ID);
        }
        if (StringUtils.isEmpty(sessionId)) {
            sessionId = request.getHeaders().getFirst(WebSocketResource.SESSION_ID);
        }
        if (StringUtils.isEmpty(sessionId)) {
            logger.error("<------------APP端握手认证失败,会话信息缺失----------->");
            return false;
        }

        logger.info("<------------APP端握手认证, sessionId: {}----------->", sessionId);
        
		if (!AppSessionResource.isActiveSession(sessionId)) {
			logger.error("<------------APP端握手认证失败,登陆信息过期, sessionId: {}----------->", sessionId);
			return false;
		}

		//会话信息放进session属性
		Map<String, Object> loginUserInfo = AppSessionResource.getUserInfo(sessionId);
		attributes.put(WebSocketResource.SK_USER_INFO, loginUserInfo);

		//logger.info("<------------APP端握手之前----------->");

		return true;
	}

	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
			Exception exception) {
		logger.info("<------------APP端握手成功----------->");
	}

}
