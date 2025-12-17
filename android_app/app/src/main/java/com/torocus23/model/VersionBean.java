package com.torocus23.model;

public class VersionBean {


    /**
     * updateContent : 1、修复部分显示问题 2、增加修改用户身份信息功能
     * isShowWin : true
     * version : 1.2
     * runEnv : dev
     * isForced : true  是否强制更新
     */

    private String updateContent;
    private boolean isShowWin;
    private String version;
    private String runEnv;
    private boolean isForced;
    private String downloadUrl;

    public String getUpdateContent() {
        return updateContent;
    }

    public void setUpdateContent(String updateContent) {
        this.updateContent = updateContent;
    }

    public boolean isIsShowWin() {
        return isShowWin;
    }

    public void setIsShowWin(boolean isShowWin) {
        this.isShowWin = isShowWin;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getRunEnv() {
        return runEnv;
    }

    public void setRunEnv(String runEnv) {
        this.runEnv = runEnv;
    }

    public boolean isIsForced() {
        return isForced;
    }

    public void setIsForced(boolean isForced) {
        this.isForced = isForced;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
