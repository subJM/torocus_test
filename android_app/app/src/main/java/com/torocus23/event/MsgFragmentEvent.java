package com.torocus23.event;

public class MsgFragmentEvent {
    private int type;

    public MsgFragmentEvent(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
