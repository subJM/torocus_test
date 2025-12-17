package com.brsx.torocus.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 广告表
 *
 * @author king
 * @email brsx@soft.com
 * @date 2019-12-20 17:18:40
 */
public class Advert implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    private Long id;
    /**
     * 名称
     */
    private String name;
    /**
     * 类型: carousel 轮播广告   startup 起动广告  pay支付广告  redpk红包广告
     */
    private String type;

    private String typeName;
    /**
     * 创建日期
     */
    private Date gmtCreate;
    /**
     * 修改日期
     */
    private Date gmtModified;
    /**
     * 是否已删除  1已删除 0正常
     */
    private Integer isDelete;
    /**
     * 状态  1启用 0禁用
     */
    private Integer status;

    /**
     * 规格约束
     */
    private String mediaSpecifications;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getGmtCreate() {
        return gmtCreate;
    }

    public void setGmtCreate(Date gmtCreate) {
        this.gmtCreate = gmtCreate;
    }

    public Date getGmtModified() {
        return gmtModified;
    }

    public void setGmtModified(Date gmtModified) {
        this.gmtModified = gmtModified;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getMediaSpecifications() {
        return mediaSpecifications;
    }

    public void setMediaSpecifications(String mediaSpecifications) {
        this.mediaSpecifications = mediaSpecifications;
    }
}
