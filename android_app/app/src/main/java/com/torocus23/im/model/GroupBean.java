package com.torocus23.im.model;

import java.io.Serializable;

/**
 * created by lj on 2019/11/8 0008.
 */
public class GroupBean implements Serializable {


    /**
     * id : 764
     * type : null
     * name : 群1
     * img : null
     * creator : 200002
     * owner : 200002
     * levels : null
     * attributes : null
     * notice : null
     * created : null
     * modifyed : null
     * nospeak : 1
     * status : 1
     * isDel : 0
     * memberNum : 0
     * managerNum : 0
     * managerIds : null
     */

    private String id;
    private Object type;
    private String name;
    private String img;
    private String creator;
    private String owner;
    private String attributes;
    private String notice;
    private int nospeak;
    private int status;
    private int isDel;
    private int memberNum;
    private int managerNum;
    private String managerIds;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Object getType() {
        return type;
    }

    public void setType(Object type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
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

    public int getNospeak() {
        return nospeak;
    }

    public void setNospeak(int nospeak) {
        this.nospeak = nospeak;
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

    public int getMemberNum() {
        return memberNum;
    }

    public void setMemberNum(int memberNum) {
        this.memberNum = memberNum;
    }

    public int getManagerNum() {
        return managerNum;
    }

    public void setManagerNum(int managerNum) {
        this.managerNum = managerNum;
    }

    public String getManagerIds() {
        return managerIds;
    }

    public void setManagerIds(String managerIds) {
        this.managerIds = managerIds;
    }
}
