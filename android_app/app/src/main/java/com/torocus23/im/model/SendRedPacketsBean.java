package com.torocus23.im.model;

public class SendRedPacketsBean {

    /**
     * redPacketStatus : wait
     * msgId : 68
     * redPacketId : 38
     */

    private String redPacketStatus;
    private String msgId;
    private String redPacketId;

    public String getRedPacketStatus() {
        return redPacketStatus;
    }

    public void setRedPacketStatus(String redPacketStatus) {
        this.redPacketStatus = redPacketStatus;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public String getRedPacketId() {
        return redPacketId;
    }

    public void setRedPacketId(String redPacketId) {
        this.redPacketId = redPacketId;
    }
}
