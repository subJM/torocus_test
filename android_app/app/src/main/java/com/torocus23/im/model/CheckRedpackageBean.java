package com.torocus23.im.model;

import java.util.List;

public class CheckRedpackageBean {


    /**
     * isReceive : 0
     * isRpNull : 1
     * redPackets : {"id":1,"chatGroupLogId":1,"type":"luck","uid":2,"amount":1,"num":1,"message":"1","expireTime":1598667547000,"created":1598665747000,"modifyed":null,"status":"wait","thunderValues":null,"odds":null}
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
         * id : 1
         * chatGroupLogId : 1
         * type : luck
         * uid : 2
         * amount : 1.0
         * num : 1
         * message : 1
         * expireTime : 1598667547000
         * created : 1598665747000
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
        private Object thunderValues;
        private Object odds;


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

        public Object getThunderValues() {
            return thunderValues;
        }

        public void setThunderValues(Object thunderValues) {
            this.thunderValues = thunderValues;
        }

        public Object getOdds() {
            return odds;
        }

        public void setOdds(Object odds) {
            this.odds = odds;
        }

    }

    public static class UsersBean{

        /**
         * isThundered : null
         * amount : 0.31
         * createTime : 1598674683000
         * phone : 13522222222
         * oddAmount : null
         * nickname : 逆袭
         * headUrl : /headimg/20200829/afab7e9a74354d5cada8582225c43cdd.jpg
         * id : 3
         */

        private int isThundered;
        private String amount;
        private long createTime;
        private long phone;
        private Object oddAmount;
        private String nickname;
        private String headUrl;
        private String id;

        public int getIsThundered() {
            return isThundered;
        }

        public void setIsThundered(int isThundered) {
            this.isThundered = isThundered;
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

        public long getPhone() {
            return phone;
        }

        public void setPhone(long phone) {
            this.phone = phone;
        }

        public Object getOddAmount() {
            return oddAmount;
        }

        public void setOddAmount(Object oddAmount) {
            this.oddAmount = oddAmount;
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
    }
}
