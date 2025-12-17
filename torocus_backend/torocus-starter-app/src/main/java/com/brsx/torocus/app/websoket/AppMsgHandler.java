package com.brsx.torocus.app.websoket;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.service.IChatMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;
import java.util.Locale;


@Component
public class AppMsgHandler extends TextWebSocketHandler {
	
	private Logger logger = LoggerFactory.getLogger(AppMsgHandler.class);
	
	@Resource(name = "chatMessageServiceImplRelease")
	private IChatMessageService chatMessageService;
	
	
	
	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
		super.afterConnectionClosed(session, status);
		//回话断开
		WebSocketResource.removeAppSession(session);
		WebSocketResource.removeAppExpireSession();
	}
	
	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		super.afterConnectionEstablished(session);
		WebSocketResource.putAppSession(session);
	}
	
	
	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		super.handleTextMessage(session, message);
		//logger.info("<-----------收到消息-------------->" + message.getPayload());
		try {
			JSONObject receiveMsg = JSONObject.parseObject(message.getPayload());
			String language = receiveMsg.getString("globalLanguage");
			if (language == null || "".equals(language)) {
				language = "zh_CN";
			}

			String[] languageSp = language.split("_");
			Locale locale = new Locale(languageSp[0], languageSp[1]);
			I18nMessageUtil.initCurrentEvn(locale);
		}catch (Exception e){
			e.printStackTrace();
		}
		chatMessageService.handleTextMessage(session, message);
	}
	
	
	@Override
	public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
		super.handleTransportError(session, exception);
		logger.error("-----app------>>handleTransportError:", exception.getMessage());
		session.close(CloseStatus.NORMAL);
	}
}
