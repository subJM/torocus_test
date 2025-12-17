package com.brsx.torocus.admin.websoket;

import com.brsx.torocus.common.resource.PcSessionResource;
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

/**
 * pc端websocket握手拦截器
 *
 * @author Administrator
 */
@Component
public class PcHandShakeInterceptor implements HandshakeInterceptor {

    private Logger logger = LoggerFactory.getLogger(PcHandShakeInterceptor.class);

    /**
     * 握手之前
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
                                   Map<String, Object> attributes) throws Exception {

        ServletServerHttpRequest servletServerHttpRequest = (ServletServerHttpRequest) request;
        String sessionId = servletServerHttpRequest.getServletRequest().getParameter(WebSocketResource.SESSION_ID);
        if (StringUtils.isEmpty(sessionId)) {
            logger.error("<------------pc端握手认证失败,会话信息缺失----------->");
            return false;
        }

        if (!PcSessionResource.isActiveSession(sessionId)) {
            logger.error("<------------pc端握手认证失败,登陆信息过期----------->");
            return false;
        }

        //会话信息放进session属性
        Map<String, Object> loginUserInfo = PcSessionResource.getUserInfo(sessionId);
        attributes.put(WebSocketResource.SK_USER_INFO, loginUserInfo);


        //logger.info("<------------pc端握手之前----------->");

        return true;
    }

    /**
     * 握手之后
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
                               Exception exception) {
        logger.info("<------------pc端握手成功----------->");
    }

}
