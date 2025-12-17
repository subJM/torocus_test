package com.brsx.torocus.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 广告媒体表
 *
 * @author king
 * @email brsx@soft.com
 * @date 2019-12-20 17:14:06
 */
public class AdvertMedia implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    private Long id;
    /**
     * 广告id
     */
    private Long advertId;
    /**
     * 标题
     */
    private String title;
    /**
     * 排序
     */
    private Integer seq;
    /**
     * 文件地址
     */
    private String dataUrl;
    /**
     * 链接地址
     */
    private String linkUrl;
    /**
     * 创建日期
     */
    private Date gmtCreate;
    /**
     * 修改日期
     */
    private Date gmtModified;

    /**
     * 跳转类型
     */
    private String jumpType;
    private String jumpTypeName;

    /**
     * 点击数
     */
    private Long clickCount;

    /**
     * 跳转参数
     */
    private String jumpParams;

    /**
     * 是否删除
     */
    private Integer isDelete;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     *
     */
    private String scope;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAdvertId() {
        return advertId;
    }

    public void setAdvertId(Long advertId) {
        this.advertId = advertId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
    }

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

    public Date getGmtCreate() {
        return gmtCreate;
    }

    public void setGmtCreate(Date gmtCreate) {
        this.gmtCreate = gmtCreate;
    }

    public String getJumpType() {
        return jumpType;
    }

    public void setJumpType(String jumpType) {
        this.jumpType = jumpType;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }

    public String getJumpParams() {
        return jumpParams;
    }

    public void setJumpParams(String jumpParams) {
        this.jumpParams = jumpParams;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getJumpTypeName() {
        return jumpTypeName;
    }

    public void setJumpTypeName(String jumpTypeName) {
        this.jumpTypeName = jumpTypeName;
    }

    public Date getGmtModified() {
        return gmtModified;
    }

    public void setGmtModified(Date gmtModified) {
        this.gmtModified = gmtModified;
    }
}
