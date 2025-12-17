package com.torocus23.webscoket.interfaces;

import okhttp3.WebSocket;
import okio.ByteString;

/**
 * Describe:2.创建一个socket接口IWsManager
 * 主要用于封装长连接所需要的方法
 **/
public interface IWsManager {
    WebSocket getWebSocket();

    void startConnect();

    void stopConnect();

    boolean isWsConnected();

    int getCurrentStatus();

    void setCurrentStatus(int currentStatus);

    boolean sendMessage(String msg);

    boolean sendMessage(ByteString byteString);
}

