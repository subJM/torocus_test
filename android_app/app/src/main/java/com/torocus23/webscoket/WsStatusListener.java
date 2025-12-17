package com.torocus23.webscoket;

import okhttp3.Response;
import okio.ByteString;

/**
 * Describe:3.创建长连接状态监听类WsStatusListener
 * 创建一个抽象类，定义不同状态的方法
 **/
public abstract class WsStatusListener {
    public void onOpen(Response response) {
    }

    public void onMessage(String text) {
    }

    public void onMessage(ByteString bytes) {
    }

    public void onReconnect() {

    }

    public void onClosing(int code, String reason) {
    }


    public void onClosed(int code, String reason) {
    }

    public void onFailure(Throwable t, Response response) {
    }
}
