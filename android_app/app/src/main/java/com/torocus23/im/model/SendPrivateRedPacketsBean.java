package com.torocus23.im.model;

public class SendPrivateRedPacketsBean {


    /**
     * msg : string
     * msgType : string
     * recipientId : 0
     * redPacketsAmount : string
     * senderId : 0
     */

    private String msg;
    private String msgType;
    private String recipientId;
    private String redPacketsAmount;
    private String senderId;

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getRedPacketsAmount() {
        return redPacketsAmount;
    }

    public void setRedPacketsAmount(String redPacketsAmount) {
        this.redPacketsAmount = redPacketsAmount;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
}
