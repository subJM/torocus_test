package com.torocus23.im.model;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

@Entity
public class ChatRecord {
    @Id
    private Long id;//自增ID
    private String userId;//当前用户Id
    private Long msgId;//消息id
    private String chatId;//会话id
    private String type;//单/群聊
    private String msgType;//消息类型
    private String msg;//消息
    private int unReadMsgNum;//未读消息数量
    private Long created;//时间
    @Generated(hash = 964843874)
    public ChatRecord(Long id, String userId, Long msgId, String chatId,
            String type, String msgType, String msg, int unReadMsgNum,
            Long created) {
        this.id = id;
        this.userId = userId;
        this.msgId = msgId;
        this.chatId = chatId;
        this.type = type;
        this.msgType = msgType;
        this.msg = msg;
        this.unReadMsgNum = unReadMsgNum;
        this.created = created;
    }
    @Generated(hash = 1442974643)
    public ChatRecord() {
    }
    public Long getId() {
        return this.id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getUserId() {
        return this.userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public Long getMsgId() {
        return this.msgId;
    }
    public void setMsgId(Long msgId) {
        this.msgId = msgId;
    }
    public String getChatId() {
        return this.chatId;
    }
    public void setChatId(String chatId) {
        this.chatId = chatId;
    }
    public String getType() {
        return this.type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getMsgType() {
        return this.msgType;
    }
    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }
    public String getMsg() {
        return this.msg;
    }
    public void setMsg(String msg) {
        this.msg = msg;
    }
    public int getUnReadMsgNum() {
        return this.unReadMsgNum;
    }
    public void setUnReadMsgNum(int unReadMsgNum) {
        this.unReadMsgNum = unReadMsgNum;
    }
    public Long getCreated() {
        return this.created;
    }
    public void setCreated(Long created) {
        this.created = created;
    }


}
