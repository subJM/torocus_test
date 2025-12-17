package com.torocus23.model;
public class BannerBean {

    /**
     * dataUrl : /aa/xxx.png
     * linkUrl : /aa/xxx
     * title : ceshui
     * seq : 0
     */

    private String dataUrl;
    private String linkUrl;
    private String title;
    private int seq;
    private String jumpParams;
    private String jumpType;
    private String id;

    public String getDataUrl() {
        return dataUrl;
    }

    public void setDataUrl(String dataUrl) {
        this.dataUrl = dataUrl;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
    }

    public String getJumpParams() {
        return jumpParams;
    }

    public void setJumpParams(String jumpParams) {
        this.jumpParams = jumpParams;
    }

    public String getJumpType() {
        return jumpType;
    }

    public void setJumpType(String jumpType) {
        this.jumpType = jumpType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
