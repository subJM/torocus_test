package com.torocus23.im.model;

public class PushMessage {
    private String type;//单聊 type = PRIVATE，群聊type = GROUP, 客服 type = CUSTOMER_MSG;心跳消息 type = PONG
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
        private String groupId;
        private String msgId;
        private String msg;//消息内容
        private String msgType;//消息类型 ，  文本text ， 图片image  ，红包sd_redpackets ，名片card ，群聊@所有人tip，通知notice
        private long created;
        private RedPacketsBean redPackets;
        private String depositAmount;
        private String gameLogId;
        private String gameName;
        private int gameStatus;
        private Long interval;

        private String result;  //结果
        private String recScore;//
        private String starScore;//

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

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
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

        public RedPacketsBean getRedPackets() {
            return redPackets;
        }

        public void setRedPackets(RedPacketsBean redPackets) {
            this.redPackets = redPackets;
        }

        public String getDepositAmount() {
            return depositAmount;
        }

        public void setDepositAmount(String depositAmount) {
            this.depositAmount = depositAmount;
        }

        public String getGameLogId() {
            return gameLogId;
        }

        public void setGameLogId(String gameLogId) {
            this.gameLogId = gameLogId;
        }

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public int getGameStatus() {
            return gameStatus;
        }

        public void setGameStatus(int gameStatus) {
            this.gameStatus = gameStatus;
        }

        public String getResult() {
            return result;
        }

        public void setResult(String result) {
            this.result = result;
        }

        public String getRecScore() {
            return recScore;
        }

        public void setRecScore(String recScore) {
            this.recScore = recScore;
        }

        public String getStarScore() {
            return starScore;
        }

        public void setStarScore(String starScore) {
            this.starScore = starScore;
        }
    }

    public static class RedPacketsBean{

        /**
         * amount : 2
         * chatPrivateLogId : 334
         * created : 1598582416512
         * expireTime : 1598582716512
         * id : 89
         * message : {"headUrl":"","nickName":"","uid":"6","groupName":"暴君","groupHeadImg":"\/headimg\/20200818\/3a6b7d4876e34b8099d55ef92810f0fb.jpg","remark":"2"}
         * ruid : 3
         * status : wait
         * uid : 6
         */

        private String amount;
        private String chatPrivateLogId;
        private long created;
        private long expireTime;
        private String id;
        private String message;
        private String ruid;
        private String status;
        private String uid;

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getChatPrivateLogId() {
            return chatPrivateLogId;
        }

        public void setChatPrivateLogId(String chatPrivateLogId) {
            this.chatPrivateLogId = chatPrivateLogId;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }

        public long getExpireTime() {
            return expireTime;
        }

        public void setExpireTime(long expireTime) {
            this.expireTime = expireTime;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getRuid() {
            return ruid;
        }

        public void setRuid(String ruid) {
            this.ruid = ruid;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }
    }
}
