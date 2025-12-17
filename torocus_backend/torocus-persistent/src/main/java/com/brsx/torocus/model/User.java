package com.brsx.torocus.model;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "User", description = "用户表")
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ApiModelProperty(value = "", name = "id")
    private Long id;
    /**
     * 头像
     */
    @ApiModelProperty(value = "头像", name = "headimgurl")
    private String headimgurl;
    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称", name = "nickname")
    private String nickName;
    /**
     * 1男 0 女
     */
    @ApiModelProperty(value = "1男 0 女", name = "sex")
    private Integer sex;
    /**
     * 年龄
     */
    @ApiModelProperty(value = "年龄", name = "age")
    private Integer age;
    /**
     * 真名
     */
    @ApiModelProperty(value = "真名", name = "realName")
    private String realName;
    /**
     * 注册ip.(系统用户没有)
     */
    @ApiModelProperty(value = "注册ip.(系统用户没有)", name = "regIp")
    private String regIp;
    /**
     * 最后登录ip
     */
    @ApiModelProperty(value = "最后登录ip", name = "lastLoginIp")
    private String lastLoginIp;
    /**
     * 最后登录时间
     */
    @ApiModelProperty(value = "最后登录时间", name = "lastLoginTime")
    private Date lastLoginTime;
    /**
     * 0禁用 1 启用
     */
    @ApiModelProperty(value = "0禁用 1 启用", name = "status")
    private Integer status;
    /**
     * 1手机注册 2邮箱注册
     */
    @ApiModelProperty(value = "1手机注册 2邮箱注册", name = "source")
    private Integer source;
    /**
     * 手机
     */
    @ApiModelProperty(value = "手机", name = "phone")
    private Long phone;
    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱", name = "email")
    private String email;
    /**
     * 邀请码
     */
    @ApiModelProperty(value = "邀请码", name = "inviteCode")
    private String inviteCode;
    /**
     * 代理id
     */
    @ApiModelProperty(value = "代理id", name = "agencyId")
    private Long agencyId;
    /**
     * 0未删除,1已删除
     */
    @ApiModelProperty(value = "0未删除,1已删除", name = "isDelete")
    private Integer isDelete;
    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", name = "password")
    private String password;
    /**
     * 支付密码
     */
    @ApiModelProperty(value = "支付密码", name = "payPassword")
    private String payPassword;
    /**
     *
     */
    @ApiModelProperty(value = "创建时间", name = "created")
    private Date created;
    /**
     *
     */
    @ApiModelProperty(value = "修改时间", name = "modifyed")
    private Date modifyed;
    /**
     * 个性签名
     */
    @ApiModelProperty(value = "个性签名", name = "signature")
    private String signature;

    /**
     * 比特币状态
     */
    @ApiModelProperty(value = "比特币状态", name = "bitstatus")
    private String bitstatus;
    /**
     * 提成比例
     */
    @ApiModelProperty(value = "提成比例", name = "rebateRate")
    private BigDecimal rebateRate;

    /**
     * 邀请人id
     * @return
     */
    private Long inviteId;

    /**
     * 提币限制金额
     * @return
     */
    private BigDecimal torocusOutLimits;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRegIp() {
        return regIp;
    }

    public void setRegIp(String regIp) {
        this.regIp = regIp;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPayPassword() {
        return payPassword;
    }

    public void setPayPassword(String payPassword) {
        this.payPassword = payPassword;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModifyed() {
        return modifyed;
    }

    public void setModifyed(Date modifyed) {
        this.modifyed = modifyed;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getBitstatus() {
        return bitstatus;
    }

    public void setBitstatus(String bitstatus) {
        this.bitstatus = bitstatus;
    }

	public Long getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(Long agencyId) {
		this.agencyId = agencyId;
	}

	public BigDecimal getRebateRate() {
		return rebateRate;
	}

	public void setRebateRate(BigDecimal rebateRate) {
		this.rebateRate = rebateRate;
	}

    public Long getInviteId() {
        return inviteId;
    }

    public void setInviteId(Long inviteId) {
        this.inviteId = inviteId;
    }

    public BigDecimal getTorocusOutLimits() {
        return torocusOutLimits;
    }

    public void setTorocusOutLimits(BigDecimal torocusOutLimits) {
        this.torocusOutLimits = torocusOutLimits;
    }
}
