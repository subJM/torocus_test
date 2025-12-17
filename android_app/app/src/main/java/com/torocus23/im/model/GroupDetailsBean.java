package com.torocus23.im.model;

import java.io.Serializable;
import java.util.List;

public class GroupDetailsBean implements Serializable {


    /**
     * id : 7
     * name : 群聊
     * img : null
     * creator : 3
     * owner : 3
     * levels : null
     * attributes : {"allowRedPacketsRob":true,"allowSpeak":true,"allowThunder":true,"commonPacketsAmountLimit":{"max":1000,"min":0},"jionAuth":true,"maxMemberCount":1000,"memberProtect":false,"oddsList":[{"desc":"雷红包设定","odds":1.600000000000000088817841970012523233890533447265625,"thunNum":7}],"thunderPacketsAmountLimit":{"max":1000,"min":0},"usePwd":false}
     * notice : null
     * created : 1596439812000
     * modifyed : null
     * status : 1
     * isDel : 0
     * members : [{"id":19,"groupId":7,"uid":3,"mute":0,"created":1596439817000,"modifyed":null,"managerFlag":1,"memberNickName":"帅哥美女","userType":null,"headUrl":null,"qname":null},{"id":17,"groupId":7,"uid":4,"mute":0,"created":1596439814000,"modifyed":null,"managerFlag":0,"memberNickName":"骨灰盒","userType":null,"headUrl":"/headimg/20200730/41a176e075a84438a8ce36b221679fd7.png","qname":null},{"id":18,"groupId":7,"uid":5,"mute":0,"created":1596439815000,"modifyed":null,"managerFlag":0,"memberNickName":"摩西摩西","userType":null,"headUrl":null,"qname":null}]
     * isTop : null
     * isCloseSound : null
     * isDelete : 0
     * isRemove : 0
     * managerCount : 0
     * applyCount : 0
     */

    private String id;
    private String name;
    private Object img;
    private String creator;
    private int owner;
    private Object levels;
    private String attributes;
    private String notice;
    private long created;
    private Object modifyed;
    private int status;
    private int isDel;
    private Object isTop;
    private Object isCloseSound;
    private int isDelete;
    private int isRemove;
    private int managerCount;
    private int applyCount;
    private List<MembersBean> members;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Object getImg() {
        return img;
    }

    public void setImg(Object img) {
        this.img = img;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public int getOwner() {
        return owner;
    }

    public void setOwner(int owner) {
        this.owner = owner;
    }

    public Object getLevels() {
        return levels;
    }

    public void setLevels(Object levels) {
        this.levels = levels;
    }

    public String getAttributes() {
        return attributes;
    }

    public void setAttributes(String attributes) {
        this.attributes = attributes;
    }

    public String getNotice() {
        return notice;
    }

    public void setNotice(String notice) {
        this.notice = notice;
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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getIsDel() {
        return isDel;
    }

    public void setIsDel(int isDel) {
        this.isDel = isDel;
    }

    public Object getIsTop() {
        return isTop;
    }

    public void setIsTop(Object isTop) {
        this.isTop = isTop;
    }

    public Object getIsCloseSound() {
        return isCloseSound;
    }

    public void setIsCloseSound(Object isCloseSound) {
        this.isCloseSound = isCloseSound;
    }

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }

    public int getIsRemove() {
        return isRemove;
    }

    public void setIsRemove(int isRemove) {
        this.isRemove = isRemove;
    }

    public int getManagerCount() {
        return managerCount;
    }

    public void setManagerCount(int managerCount) {
        this.managerCount = managerCount;
    }

    public int getApplyCount() {
        return applyCount;
    }

    public void setApplyCount(int applyCount) {
        this.applyCount = applyCount;
    }

    public List<MembersBean> getMembers() {
        return members;
    }

    public void setMembers(List<MembersBean> members) {
        this.members = members;
    }

    public static class MembersBean implements Serializable{
        /**
         * id : 19
         * groupId : 7
         * uid : 3
         * mute : 0
         * created : 1596439817000
         * modifyed : null
         * managerFlag : 1
         * memberNickName : 帅哥美女
         * userType : null
         * headUrl : null
         * qname : null
         */

        private String id;
        private String groupId;
        private String uid;
        private int mute;
        private long created;
        private Object modifyed;
        private int managerFlag;
        private String memberNickName;
        private int userType;
        private String headUrl;
        private String qname;
        private String action;
        private boolean isSelect;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }

        public int getMute() {
            return mute;
        }

        public void setMute(int mute) {
            this.mute = mute;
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

        public int getManagerFlag() {
            return managerFlag;
        }

        public void setManagerFlag(int managerFlag) {
            this.managerFlag = managerFlag;
        }

        public String getMemberNickName() {
            return memberNickName;
        }

        public void setMemberNickName(String memberNickName) {
            this.memberNickName = memberNickName;
        }

        public int getUserType() {
            return userType;
        }

        public void setUserType(int userType) {
            this.userType = userType;
        }

        public String getHeadUrl() {
            return headUrl;
        }

        public void setHeadUrl(String headUrl) {
            this.headUrl = headUrl;
        }

        public String getQname() {
            return qname;
        }

        public void setQname(String qname) {
            this.qname = qname;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public boolean isSelect() {
            return isSelect;
        }

        public void setSelect(boolean select) {
            isSelect = select;
        }
    }
}
