package com.brsx.torocus.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: UserLoginLog
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 10:54
 * @Description:
 */
@ApiModel(value = "UserLoginLog", description = "用户登录日志")
public class UserLoginLog implements Serializable {
    private static final long serialVersionUID = 9046933165051366580L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", name = "id")
    private Long id;
    /**
     * 用户ID
     */
    @ApiModelProperty(value = "用户ID", name = "cUid")
    private Long uid;
    /**
     * 登陆方式: 1密码登录，2验证码登录 , 3微信登录 4 qq  5 电信一键
     */
    @ApiModelProperty(value = "登陆方式: 1密码登录，2验证码登录 , 3微信登录 4 qq  5 电信一键", name = "channelType")
    private Integer channelType;
    /**
     * ip地址
     */
    @ApiModelProperty(value = "ip地址", name = "ip")
    private String ip;
    /**
     * 浏览器信息
     */
    @ApiModelProperty(value = "浏览器信息", name = "browser")
    private String browser;
    /**
     * 是否成功:0 失败  1 成功
     */
    @ApiModelProperty(value = "是否成功:0 失败  1 成功", name = "isSuccess")
    private Integer isSuccess;
    /**
     * 使用的密码(加密)
     */
    @ApiModelProperty(value = "使用的密码(加密)", name = "tryPwd")
    private String tryPwd;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", name = "remark")
    private String remark;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "created")
    private Date created;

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

    public Integer getChannelType() {
        return channelType;
    }

    public void setChannelType(Integer channelType) {
        this.channelType = channelType;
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

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }
}
