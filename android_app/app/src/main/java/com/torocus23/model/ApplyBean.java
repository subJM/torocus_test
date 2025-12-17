package com.torocus23.model;

/**
 * created by lj on 2019/11/7 0007.
 */
public class ApplyBean {


    /**
     * id : null
     * type : 0
     * uid : 3
     * fid : null
     * groupId : null
     * note :
     * remark : null
     * status : 0
     * created : 1596075866000
     * modifyed : null
     * headimgurl : /headimg/20200730/41a176e075a84438a8ce36b221679fd7.png
     * nickname : 骨灰盒
     */

    private String id;
    private int type;
    private String uid;
    private String fid;
    private String groupId;
    private String note;
    private String remark;
    private int status;
    private long created;
    private String headimgurl;
    private String nickname;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFid() {
        return fid;
    }

    public void setFid(String fid) {
        this.fid = fid;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
