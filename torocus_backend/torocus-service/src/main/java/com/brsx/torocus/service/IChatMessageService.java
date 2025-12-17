package com.brsx.torocus.service;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

public interface IChatMessageService {

    void handleTextMessage(WebSocketSession session, TextMessage message);
}
