package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 后台用户
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "SysUser", description = "后台用户")
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id", name = "id")
    private Long id;
    /**
     * 账号
     */
    @ApiModelProperty(value = "账号", name = "account")
    private String account;
    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", name = "password")
    private String password;
    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称", name = "nickname")
    private String nickName;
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
     * 0禁用 1 正常(通过)  2 待审核     3驳回
     */
    @ApiModelProperty(value = "0禁用 1 正常(通过)  2 待审核     3驳回  ", name = "status")
    private Integer status;
    /**
     * 0未删除,1已删除
     */
    @ApiModelProperty(value = "0未删除,1已删除", name = "isDelete")
    private Integer isDelete;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "created")
    private Date created;
    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间", name = "modifyed")
    private Date modifyed;
    /**
     * 职位
     */
    @ApiModelProperty(value = "类型 1 管理员 2 一级代理   3 二级代理", name = "type")
    private Integer type;
    /**
     * 类型名称
     */
    @ApiModelProperty(value = "类型 1 管理员 2 一级代理   3 二级代理", name = "typeName")
    private String typeName;
    /**
     * 邀请码
     */
    @ApiModelProperty(value = "邀请码", name = "inviteCode")
    private String inviteCode;
    /**
     * 上级代理id。只有二级代理才有
     */
    @ApiModelProperty(value = "上级代理id。只有二级代理才有", name = "agencyId")
    private Long agencyId;
    /**
     * 提成比例
     */
    @ApiModelProperty(value = "提成比例", name = "rebateRate")
    private BigDecimal rebateRate;
    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", name = "phone")
    private String phone;
    
    /**
     * 2FA Secret Key (Base32)
     */
    @ApiModelProperty(value = "2FA Secret Key", name = "twoFactorSecret")
    private String twoFactorSecret;
    
    /**
     * 2FA 활성화 여부 (0: 비활성, 1: 활성)
     */
    @ApiModelProperty(value = "2FA 활성화 여부", name = "twoFactorEnabled")
    private Integer twoFactorEnabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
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

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getTwoFactorSecret() {
        return twoFactorSecret;
    }
    
    public void setTwoFactorSecret(String twoFactorSecret) {
        this.twoFactorSecret = twoFactorSecret;
    }
    
    public Integer getTwoFactorEnabled() {
        return twoFactorEnabled;
    }
    
    public void setTwoFactorEnabled(Integer twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }
}
