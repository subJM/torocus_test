package com.torocus23.event;

import com.torocus23.im.model.PushMessage;

public class ChangeGameEvent {
    private PushMessage msg;

    public ChangeGameEvent(PushMessage msg) {
        this.msg = msg;
    }

    public PushMessage getMsg() {
        return msg;
    }

    public void setMsg(PushMessage msg) {
        this.msg = msg;
    }
}
