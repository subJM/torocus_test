package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 后台系统用户登录日志表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "SysUserLoginLog", description = "后台系统用户登录日志表")
public class SysUserLoginLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ApiModelProperty(value = "", name = "id")
    private Long id;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "uid")
    private Long uid;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "nickname")
    private String nickName;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "ip")
    private String ip;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "browser")
    private String browser;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "created")
    private Date created;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "isSuccess")
    private Integer isSuccess;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "tryPwd")
    private String tryPwd;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "remark")
    private String remark;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Integer getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(Integer isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getTryPwd() {
        return tryPwd;
    }

    public void setTryPwd(String tryPwd) {
        this.tryPwd = tryPwd;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}
