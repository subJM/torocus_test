package com.torocus23.event;

public class UnReadMsgEvent {
    private int num;

    public UnReadMsgEvent(int num) {
        this.num = num;
    }

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }
}