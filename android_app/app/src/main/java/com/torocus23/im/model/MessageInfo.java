package com.torocus23.im.model;

import java.util.List;

public class MessageInfo {


    /**
     * msgTotal : 43
     * msgObj : [{"id":131,"type":"text","uid":3,"ruid":4,"content":"阿坝","created":1598257496000,"isPush":0,"modifyed":null,"msgNum":0,"bigType":null,"friendNote":null,"friendNickname":null,"headUrl":null,"redPacketsPrivate":{"id":71,"chatPrivateLogId":158,"uid":3,"ruid":4,"amount":12,"message":"工作","status":"wait","expireTime":1598319566000,"created":1598319506000,"modifyed":null}},{"id":158,"type":"sd_redpackets","uid":3,"ruid":4,"content":"工作","created":1598319506000,"isPush":0,"modifyed":null,"msgNum":0,"bigType":null,"friendNote":null,"friendNickname":null,"headUrl":null,"redPacketsPrivate":{"id":71,"chatPrivateLogId":158,"uid":3,"ruid":4,"amount":12,"message":"工作","status":"wait","expireTime":1598319566000,"created":1598319506000,"modifyed":null}}]
     */

    private int msgTotal;
    private int showRedPacket;//1   展示    0 关闭
    private List<MsgObjBean> msgObj;

    public int getMsgTotal() {
        return msgTotal;
    }

    public void setMsgTotal(int msgTotal) {
        this.msgTotal = msgTotal;
    }

    public int getShowRedPacket() {
        return showRedPacket;
    }

    public void setShowRedPacket(int showRedPacket) {
        this.showRedPacket = showRedPacket;
    }

    public List<MsgObjBean> getMsgObj() {
        return msgObj;
    }

    public void setMsgObj(List<MsgObjBean> msgObj) {
        this.msgObj = msgObj;
    }

    public static class MsgObjBean {
        /**
         * id : 131
         * type : text
         * uid : 3
         * ruid : 4
         * content : 阿坝
         * created : 1598257496000
         * isPush : 0
         * modifyed : null
         * msgNum : 0
         * bigType : null
         * friendNote : null
         * friendNickname : null
         * headUrl : null
         * redPacketsPrivate : {"id":71,"chatPrivateLogId":158,"uid":3,"ruid":4,"amount":12,"message":"工作","status":"wait","expireTime":1598319566000,"created":1598319506000,"modifyed":null}
         */

        private int id;
        private String groupId;
        private String type;
        private String uid;
        private String ruid;
        private String content;
        private long created;
        private int isPush;
        private Object modifyed;
        private int msgNum;
        private String bigType;
        private String friendNote;
        private String friendNickname;
        private String headUrl;
        private int positionType;
        private String imageUrl;
        private RedPacketsPrivateBean redPacketsPrivate;
        private RedPacketsGroupBean redPacketsGroup;
        private String gameLogId;
        private int gameStatus;//0等待中1进行中2已拒绝3已结束
        private String depositAmount;
        private String gameName;
        private Long interval;;//自定义游戏倒计时时间


        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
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

        public String getRuid() {
            return ruid;
        }

        public void setRuid(String ruid) {
            this.ruid = ruid;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }

        public int getIsPush() {
            return isPush;
        }

        public void setIsPush(int isPush) {
            this.isPush = isPush;
        }

        public Object getModifyed() {
            return modifyed;
        }

        public void setModifyed(Object modifyed) {
            this.modifyed = modifyed;
        }

        public int getMsgNum() {
            return msgNum;
        }

        public void setMsgNum(int msgNum) {
            this.msgNum = msgNum;
        }

        public String getBigType() {
            return bigType;
        }

        public void setBigType(String bigType) {
            this.bigType = bigType;
        }

        public String getFriendNote() {
            return friendNote;
        }

        public void setFriendNote(String friendNote) {
            this.friendNote = friendNote;
        }

        public String getFriendNickname() {
            return friendNickname;
        }

        public void setFriendNickname(String friendNickname) {
            this.friendNickname = friendNickname;
        }

        public String getHeadUrl() {
            return headUrl;
        }

        public void setHeadUrl(String headUrl) {
            this.headUrl = headUrl;
        }

        public int getPositionType() {
            return positionType;
        }

        public void setPositionType(int positionType) {
            this.positionType = positionType;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public RedPacketsPrivateBean getRedPacketsPrivate() {
            return redPacketsPrivate;
        }

        public void setRedPacketsPrivate(RedPacketsPrivateBean redPacketsPrivate) {
            this.redPacketsPrivate = redPacketsPrivate;
        }

        public RedPacketsGroupBean getRedPacketsGroup() {
            return redPacketsGroup;
        }

        public void setRedPacketsGroup(RedPacketsGroupBean redPacketsGroup) {
            this.redPacketsGroup = redPacketsGroup;
        }

        public String getGameLogId() {
            return gameLogId;
        }

        public void setGameLogId(String gameLogId) {
            this.gameLogId = gameLogId;
        }

        public int getGameStatus() {
            return gameStatus;
        }

        public void setGameStatus(int gameStatus) {
            this.gameStatus = gameStatus;
        }

        public String getDepositAmount() {
            return depositAmount;
        }

        public void setDepositAmount(String depositAmount) {
            this.depositAmount = depositAmount;
        }

        public String getGameName() {
            return gameName;
        }

        public void setGameName(String gameName) {
            this.gameName = gameName;
        }

        public Long getInterval() {
            return interval;
        }

        public void setInterval(Long interval) {
            this.interval = interval;
        }

        public static class RedPacketsPrivateBean {
            /**
             * id : 71
             * chatPrivateLogId : 158
             * uid : 3
             * ruid : 4
             * amount : 12
             * message : 工作
             * status : wait
             * expireTime : 1598319566000
             * created : 1598319506000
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

        public static class RedPacketsGroupBean{

            /**
             * id : 1
             * chatGroupLogId : null
             * type : luck
             * uid : 2
             * amount : 1.0
             * num : 1
             * message : 1
             * expireTime : null
             * created : 1598665747000
             * modifyed : null
             * status : wait
             * thunderValues : null
             * odds : null
             */

            private String id;
            private Object chatGroupLogId;
            private String type;
            private String uid;
            private String amount;
            private String num;
            private String message;
            private Object expireTime;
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

            public Object getChatGroupLogId() {
                return chatGroupLogId;
            }

            public void setChatGroupLogId(Object chatGroupLogId) {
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

            public String getNum() {
                return num;
            }

            public void setNum(String num) {
                this.num = num;
            }

            public String getMessage() {
                return message;
            }

            public void setMessage(String message) {
                this.message = message;
            }

            public Object getExpireTime() {
                return expireTime;
            }

            public void setExpireTime(Object expireTime) {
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
    }
}
