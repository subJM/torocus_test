package com.torocus23.im.model;

public class SendGroupRedPackets {


    /**
     * msg : 4
     * uid : 2
     * msgType : sd_redpackets
     * created : 1598679187670
     * msgId : 4
     * redPackets : {"id":4,"chatGroupLogId":4,"type":"luck","uid":2,"amount":4,"num":4,"message":"4","expireTime":1598680987690,"created":1598679187690,"modifyed":null,"status":"wait","thunderValues":null,"odds":null}
     */

    private String msg;
    private int uid;
    private String msgType;
    private long created;
    private String msgId;
    private RedPacketsBean redPackets;

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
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

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public RedPacketsBean getRedPackets() {
        return redPackets;
    }

    public void setRedPackets(RedPacketsBean redPackets) {
        this.redPackets = redPackets;
    }

    public static class RedPacketsBean {
        /**
         * id : 4
         * chatGroupLogId : 4
         * type : luck
         * uid : 2
         * amount : 4
         * num : 4
         * message : 4
         * expireTime : 1598680987690
         * created : 1598679187690
         * modifyed : null
         * status : wait
         * thunderValues : null
         * odds : null
         */

        private String id;
        private String chatGroupLogId;
        private String type;
        private String uid;
        private String amount;
        private int num;
        private String message;
        private long expireTime;
        private long created;
        private Object modifyed;
        private String status;
        private String thunderValues;
        private String odds;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getChatGroupLogId() {
            return chatGroupLogId;
        }

        public void setChatGroupLogId(String chatGroupLogId) {
            this.chatGroupLogId = chatGroupLogId;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public int getNum() {
            return num;
        }

        public void setNum(int num) {
            this.num = num;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public long getExpireTime() {
            return expireTime;
        }

        public void setExpireTime(long expireTime) {
            this.expireTime = expireTime;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }

        public Object getModifyed() {
            return modifyed;
        }

        public void setModifyed(Object modifyed) {
            this.modifyed = modifyed;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getThunderValues() {
            return thunderValues;
        }

        public void setThunderValues(String thunderValues) {
            this.thunderValues = thunderValues;
        }

        public String getOdds() {
            return odds;
        }

        public void setOdds(String odds) {
            this.odds = odds;
        }
    }
}
