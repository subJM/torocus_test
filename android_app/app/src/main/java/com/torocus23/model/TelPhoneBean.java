package com.torocus23.model;

public class TelPhoneBean {


    /**
     * isExists : false
     * phone : 13679799477
     * isFriends : false
     * existsInfo : {"nickName":"你好吗？wo","headimgurl":"/headimg/20200829/7568a1f7df23433cb79c1a7f792f5d4e.png","id":16}
     * friendInfo : {"note":"","created":1600252595000}
     */

    private boolean isExists;
    private String phone;
    private boolean isFriends;
    private ExistsInfoBean existsInfo;
    private FriendInfoBean friendInfo;

    public boolean isIsExists() {
        return isExists;
    }

    public void setIsExists(boolean isExists) {
        this.isExists = isExists;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isIsFriends() {
        return isFriends;
    }

    public void setIsFriends(boolean isFriends) {
        this.isFriends = isFriends;
    }

    public ExistsInfoBean getExistsInfo() {
        return existsInfo;
    }

    public void setExistsInfo(ExistsInfoBean existsInfo) {
        this.existsInfo = existsInfo;
    }

    public FriendInfoBean getFriendInfo() {
        return friendInfo;
    }

    public void setFriendInfo(FriendInfoBean friendInfo) {
        this.friendInfo = friendInfo;
    }

    public static class ExistsInfoBean {
        /**
         * nickName : 你好吗？wo
         * headimgurl : /headimg/20200829/7568a1f7df23433cb79c1a7f792f5d4e.png
         * id : 16
         */

        private String nickName;
        private String headimgurl;
        private String id;

        public String getNickName() {
            return nickName;
        }

        public void setNickName(String nickName) {
            this.nickName = nickName;
        }

        public String getHeadimgurl() {
            return headimgurl;
        }

        public void setHeadimgurl(String headimgurl) {
            this.headimgurl = headimgurl;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }

    public static class FriendInfoBean {
        /**
         * note :
         * created : 1600252595000
         */

        private String note;
        private long created;

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }

        public long getCreated() {
            return created;
        }

        public void setCreated(long created) {
            this.created = created;
        }
    }
}
