package com.brsx.torocus.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * @autor: yl
 * @date: 2020/9/28 002816:22
 * @Description //TODO
 */
public class UserLoginLogDto implements Serializable {

    private static final long serialVersionUID = 2899982691993104030L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", name = "id")
    private Long id;
    /**
     * 登陆方式: 1密码登录，2验证码登录 , 3微信登录 4 qq  5 电信一键
     */
    @ApiModelProperty(value = "登陆方式: 1密码登录，2验证码登录 , 3微信登录 4 qq  5 电信一键", name = "channelType")
    private String channelType;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "created")
    private Date created;
    /**
     * 手机
     */
    @ApiModelProperty(value = "手机", name = "phone")
    private String phone;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannelType() {
        return channelType;
    }

    public void setChannelType(String channelType) {
        this.channelType = channelType;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
