package com.torocus23.im.model;

public class SendMessage {
    private String type;//单聊 type = PRIVATE，群聊type = GROUP, 客服 type = CUSTOMER_MSG,type = RD_GAME_SCORE_CHANGE;心跳消息 type = PONG
    public DataBean data;
    private String globalLanguage;


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getGlobalLanguage() {
        return globalLanguage;
    }

    public void setGlobalLanguage(String globalLanguage) {
        this.globalLanguage = globalLanguage;
    }

    public static class DataBean{
        private String uid;  //发送人id
        private String ruid;//接收人id
        private String msgId;
        private String groupId;
        private String msg;//消息内容
        private String msgType;//消息类型 ，  文本text ， 图片image  ，红包sd_redpackets ，名片card ，群聊@所有人tip，通知notice
        private long created;
        private String redPacketId;//红包id
        private String redPacketsAmount;//红包金额
        private String redPacketsNum;//红包数量
        private String redPacketsType;//红包类型
        private String thunderValues;//雷值
        private String redPacketsOdds;//赔率
        private Long interval;



        public Long getInterval() {
            return interval;
        }

        public void setInterval(Long interval) {
            this.interval = interval;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getRuid() {
            return ruid;
        }

        public void setRuid(String ruid) {
            this.ruid = ruid;
        }

        public String getMsgId() {
            return msgId;
        }

        public void setMsgId(String msgId) {
            this.msgId = msgId;
        }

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

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getRedPacketId() {
            return redPacketId;
        }

        public void setRedPacketId(String redPacketId) {
            this.redPacketId = redPacketId;
        }

        public String getRedPacketsAmount() {
            return redPacketsAmount;
        }

        public void setRedPacketsAmount(String redPacketsAmount) {
            this.redPacketsAmount = redPacketsAmount;
        }

        public String getRedPacketsNum() {
            return redPacketsNum;
        }

        public void setRedPacketsNum(String redPacketsNum) {
            this.redPacketsNum = redPacketsNum;
        }

        public String getRedPacketsType() {
            return redPacketsType;
        }

        public void setRedPacketsType(String redPacketsType) {
            this.redPacketsType = redPacketsType;
        }

        public String getThunderValues() {
            return thunderValues;
        }

        public void setThunderValues(String thunderValues) {
            this.thunderValues = thunderValues;
        }

        public String getRedPacketsOdds() {
            return redPacketsOdds;
        }

        public void setRedPacketsOdds(String redPacketsOdds) {
            this.redPacketsOdds = redPacketsOdds;
        }

    }
}
