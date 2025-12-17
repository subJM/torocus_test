package com.torocus23.im.model;

public class CheckPrivateRedpackageBean {


    /**
     * phone : 13511111111
     * nickname : 倪敏
     * headUrl : /headimg/20200829/ab83abf8904f452cabe1dbac039ed853.jpg
     * id : 2
     * redPackets : {"id":3,"chatPrivateLogId":9,"uid":2,"ruid":4,"amount":5,"message":"50","status":"wait","expireTime":1598680759000,"created":1598680459000,"modifyed":null}
     */

    private String phone;
    private String nickname;
    private String headUrl;
    private String id;
    private RedPacketsBean redPackets;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getHeadUrl() {
        return headUrl;
    }

    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public RedPacketsBean getRedPackets() {
        return redPackets;
    }

    public void setRedPackets(RedPacketsBean redPackets) {
        this.redPackets = redPackets;
    }

    public static class RedPacketsBean {
        /**
         * id : 3
         * chatPrivateLogId : 9
         * uid : 2
         * ruid : 4
         * amount : 5.0
         * message : 50
         * status : wait
         * expireTime : 1598680759000
         * created : 1598680459000
         * modifyed : null
         */

        private String id;
        private String chatPrivateLogId;
        private String uid;
        private String ruid;
        private String amount;
        private String message;
        private String status;
        private long expireTime;
        private long created;
        private Object modifyed;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getChatPrivateLogId() {
            return chatPrivateLogId;
        }

        public void setChatPrivateLogId(String chatPrivateLogId) {
            this.chatPrivateLogId = chatPrivateLogId;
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

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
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
    }
}
