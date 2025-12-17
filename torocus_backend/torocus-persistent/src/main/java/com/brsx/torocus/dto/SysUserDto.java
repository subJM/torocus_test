package com.brsx.torocus.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @autor: yl
 * @date: 2020/10/23 002316:49
 * @Description //TODO 代理管理返回数据封装
 */
public class SysUserDto implements Serializable {
    private static final long serialVersionUID = 1177259795135339681L;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id", name = "id")
    private Long id;
    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称", name = "nickname")
    private String nickName;
    /**
     * 所属总公司id
     */
    @ApiModelProperty(value = "所属总公司id", name = "belongHeadOfficeId")
    private String belongHeadOfficeId;
    /**
     * 所属一级代理id
     */
    @ApiModelProperty(value = "所属一级代理id", name = "belongOneAgentId")
    private String belongOneAgentId;
    /**
     * 所属二级代理id
     */
    @ApiModelProperty(value = "所属二级代理id", name = "belongTwoAgentId")
    private String belongTwoAgentId;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "created")
    private Date created;
    /**
     * 类型名称
     */
    @ApiModelProperty(value = "类型 1 管理员 2 一级代理   3 二级代理", name = "typeName")
    private String typeName;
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
     * 邀请码
     */
    @ApiModelProperty(value = "邀请码", name = "inviteCode")
    private String inviteCode;
    /**
     * 二级代理数量
     */
    @ApiModelProperty(value = "二级代理数量", name = "twoAgentNumber")
    private int twoAgentNumber;
    /**
     * 用户数量
     */
    @ApiModelProperty(value = "用户数量", name = "userNumber")
    private Long userNumber;
    /**
     * 当日新增数量
     */
    @ApiModelProperty(value = "当日新增数量", name = "dayUserNumber")
    private Long dayUserNumber;
    /**
     * 总局数
     */
    @ApiModelProperty(value = "总局数", name = "totalGames")
    private Integer totalGames;
    /**
     * 用户每天局数
     */
    @ApiModelProperty(value = "用户每天局数", name = "dayUserGames")
    private Integer dayUserGames;
    /**
     * 总收入
     */
    @ApiModelProperty(value = "总收入", name = "totalMoney")
    private String totalMoney;
    /**
     * 当天收入
     */
    @ApiModelProperty(value = "当天收入", name = "dayIncome")
    private String dayIncome;
    /**
     * 总消耗
     */
    @ApiModelProperty(value = "总消耗", name = "totalMoney")
    private Integer totalConsume;
    /**
     * 当天收入
     */
    @ApiModelProperty(value = "当天消耗", name = "dayIncome")
    private Integer dayConsume;
    /**
     * 用户状态
     */
    @ApiModelProperty(value = "状态", name = "status")
    private Integer status;
    private Long agencyId;

    public Long getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBelongHeadOfficeId() {
        return belongHeadOfficeId;
    }

    public void setBelongHeadOfficeId(String belongHeadOfficeId) {
        this.belongHeadOfficeId = belongHeadOfficeId;
    }

    public String getBelongOneAgentId() {
        return belongOneAgentId;
    }

    public void setBelongOneAgentId(String belongOneAgentId) {
        this.belongOneAgentId = belongOneAgentId;
    }

    public String getBelongTwoAgentId() {
        return belongTwoAgentId;
    }

    public void setBelongTwoAgentId(String belongTwoAgentId) {
        this.belongTwoAgentId = belongTwoAgentId;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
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

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public int getTwoAgentNumber() {
        return twoAgentNumber;
    }

    public void setTwoAgentNumber(int twoAgentNumber) {
        this.twoAgentNumber = twoAgentNumber;
    }

    public Long getUserNumber() {
        return userNumber;
    }

    public void setUserNumber(Long userNumber) {
        this.userNumber = userNumber;
    }

    public Long getDayUserNumber() {
        return dayUserNumber;
    }

    public void setDayUserNumber(Long dayUserNumber) {
        this.dayUserNumber = dayUserNumber;
    }

    public Integer getTotalGames() {
        return totalGames;
    }

    public void setTotalGames(Integer totalGames) {
        this.totalGames = totalGames;
    }

    public Integer getDayUserGames() {
        return dayUserGames;
    }

    public void setDayUserGames(Integer dayUserGames) {
        this.dayUserGames = dayUserGames;
    }

    public String getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(String totalMoney) {
        this.totalMoney = totalMoney;
    }

    public String getDayIncome() {
        return dayIncome;
    }

    public void setDayIncome(String dayIncome) {
        this.dayIncome = dayIncome;
    }

    public Integer getTotalConsume() {
        return totalConsume;
    }

    public void setTotalConsume(Integer totalConsume) {
        this.totalConsume = totalConsume;
    }

    public Integer getDayConsume() {
        return dayConsume;
    }

    public void setDayConsume(Integer dayConsume) {
        this.dayConsume = dayConsume;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
