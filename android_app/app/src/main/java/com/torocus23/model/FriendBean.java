package com.torocus23.model;

import java.io.Serializable;

public class FriendBean implements Serializable {

    /**
     * signature : null
     * nickName : 帅哥
     * sex : 1
     * headimgurl : null
     * isFriend : 1
     * id : 3
     */

    private String signature;
    private String nickName;
    private int sex;
    private String headImgUrl;
    private int isFriend;// 0不是好友  1是好友
    private String id;
    private String note;
    private String fid;

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public String getHeadImgUrl() {
        return headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl;
    }

    public int getIsFriend() {
        return isFriend;
    }

    public void setIsFriend(int isFriend) {
        this.isFriend = isFriend;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getFid() {
        return fid;
    }

    public void setFid(String fid) {
        this.fid = fid;
    }

}
