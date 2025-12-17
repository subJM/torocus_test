package com.torocus23.im.model;

import java.io.Serializable;
import java.util.List;

public class GroupApplyBean implements Serializable {
    private int total;
    private int totalPage;
    private int pageSize;
    private List<ListBean> list;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public List<ListBean> getList() {
        return list;
    }

    public void setList(List<ListBean> list) {
        this.list = list;
    }

    public static class ListBean{
       private String id;
       private String type;
       private String uid;
       private String fid;
       private String groupId;
       private String note;
       private int status;
       private long created;
       private String nickname;
       private String headImgUrl;

       public String getId() {
           return id;
       }

       public void setId(String id) {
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

       public String getNickname() {
           return nickname;
       }

       public void setNickname(String nickname) {
           this.nickname = nickname;
       }

       public String getHeadImgUrl() {
           return headImgUrl;
       }

       public void setHeadImgUrl(String headImgUrl) {
           this.headImgUrl = headImgUrl;
       }
   }
}

