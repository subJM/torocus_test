package com.brsx.torocus.app.config;

import com.brsx.torocus.app.websoket.AppHandShakeInterceptor;
import com.brsx.torocus.app.websoket.AppMsgHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

import javax.annotation.Resource;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

	@Resource
	private AppMsgHandler appMsgHandler;
	@Resource
	private AppHandShakeInterceptor appHandShakeInterceptor;
	
	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		registry.addHandler(appMsgHandler, "/appwbsocket").
			addInterceptors(appHandShakeInterceptor).setAllowedOrigins("*");
	}
	
	@Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(20480);
        container.setMaxBinaryMessageBufferSize(20480);
		container.setAsyncSendTimeout(300000l); // 300초로 증가
        container.setMaxSessionIdleTimeout(1000 * 60 * 60 * 24l); // 24시간으로 증가
        return container;
    }

}
