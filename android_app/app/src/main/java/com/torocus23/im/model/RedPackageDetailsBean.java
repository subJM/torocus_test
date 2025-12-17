package com.torocus23.im.model;

import java.util.List;

/**
 * created by lj on 2019/11/28 0028.
 */
public class RedPackageDetailsBean {


    /**
     * phone : 11111111113
     * nickname : 乌龟
     * id : 42
     * redPackets : {"id":36,"chatPrivateLogId":872,"uid":40,"ruid":42,"amount":3,"message":"{\"headUrl\":\"\",\"nickName\":\"张三\",\"remark\":\"\",\"uid\":\"40\"}","status":"receive","expireTime":1575001040000,"created":1574914640000,"modifyed":1574915374000}
     * account : 531190
     */
    private int isReceive;
    private int isRpNull;
    private RedPacketsBean redPackets;
    private List<UsersBean> users;

    public int getIsReceive() {
        return isReceive;
    }

    public void setIsReceive(int isReceive) {
        this.isReceive = isReceive;
    }

    public int getIsRpNull() {
        return isRpNull;
    }

    public void setIsRpNull(int isRpNull) {
        this.isRpNull = isRpNull;
    }

    public RedPacketsBean getRedPackets() {
        return redPackets;
    }

    public void setRedPackets(RedPacketsBean redPackets) {
        this.redPackets = redPackets;
    }


    public List<UsersBean> getUsers() {
        return users;
    }

    public void setUsers(List<UsersBean> users) {
        this.users = users;
    }

    public static class RedPacketsBean {
        /**
         * id : 36
         * chatPrivateLogId : 872
         * uid : 40
         * ruid : 42
         * amount : 3.0
         * message : {"headUrl":"","nickName":"张三","remark":"","uid":"40"}
         * status : receive
         * expireTime : 1575001040000
         * created : 1574914640000
         * modifyed : 1574915374000
         */

        private String id;
        private String chatPrivateLogId;
        private String uid;
        private String ruid;
        private String amount;
        private String message;
        private String status;
        private String expireTime;
        private String created;
        private String modifyed;
        private String num;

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

        public String getExpireTime() {
            return expireTime;
        }

        public void setExpireTime(String expireTime) {
            this.expireTime = expireTime;
        }

        public String getCreated() {
            return created;
        }

        public void setCreated(String created) {
            this.created = created;
        }

        public String getModifyed() {
            return modifyed;
        }

        public void setModifyed(String modifyed) {
            this.modifyed = modifyed;
        }

        public String getNum() {
            return num;
        }

        public void setNum(String num) {
            this.num = num;
        }
    }

    public static class UsersBean{
        private String id;
        private String nickname;
        private String headUrl;
        private String amount;
        private long createTime;
        private int isThundered;//1中雷
        private String oddAmount;//赔偿

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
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

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public long getCreateTime() {
            return createTime;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }

        public int getIsThundered() {
            return isThundered;
        }

        public void setIsThundered(int isThundered) {
            this.isThundered = isThundered;
        }

        public String getOddAmount() {
            return oddAmount;
        }

        public void setOddAmount(String oddAmount) {
            this.oddAmount = oddAmount;
        }
    }
}
