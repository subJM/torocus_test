package com.brsx.torocus.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @autor: yl
 * @date: 2020/10/26 002618:11
 * @Description //TODO
 */
public class SysUserRebateLogDto implements Serializable {
    private static final long serialVersionUID = -1011102659223881592L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", name = "id")
    private Long id;
    private Long cUserId;
    private Long winUid;
    /**
     * 游戏名称
     */
    @ApiModelProperty(value = "游戏名称", name = "gameName")
    private String gameName;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "gmtCreate")
    private Date gmtCreate;
    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称", name = "nickname")
    private String nickName;
    /**
     * 所属代理
     */
    @ApiModelProperty(value = "所属代理", name = "agentName")
    private String agentName;
    /**
     * 手机号
     */
    @ApiModelProperty(value = "手机号", name = "phone")
    private String phone;
    /**
     * 输赢
     */
    @ApiModelProperty(value = "输赢", name = "mStatus")
    private Integer mStatus;
    /**
     * 押金
     */
    @ApiModelProperty(value = "押金", name = "depositAmount")
    private BigDecimal depositAmount;
    private BigDecimal consume;
    private BigDecimal win;
    /**
     * 获得金额
     */
    @ApiModelProperty(value = "获得金额", name = "winAmount")
    private BigDecimal winAmount;
    /**
     * 获得提成
     */
    @ApiModelProperty(value = "获得提成", name = "rcAmount")
    private BigDecimal rcAmount;

    public Long getcUserId() {
        return cUserId;
    }

    public void setcUserId(Long cUserId) {
        this.cUserId = cUserId;
    }

    public Long getWinUid() {
        return winUid;
    }

    public void setWinUid(Long winUid) {
        this.winUid = winUid;
    }

    public BigDecimal getConsume() {
        return consume;
    }

    public void setConsume(BigDecimal consume) {
        this.consume = consume;
    }

    public BigDecimal getWin() {
        return win;
    }

    public void setWin(BigDecimal win) {
        this.win = win;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public Date getGmtCreate() {
        return gmtCreate;
    }

    public void setGmtCreate(Date gmtCreate) {
        this.gmtCreate = gmtCreate;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getmStatus() {
        return mStatus;
    }

    public void setmStatus(Integer mStatus) {
        this.mStatus = mStatus;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(BigDecimal winAmount) {
        this.winAmount = winAmount;
    }

    public BigDecimal getRcAmount() {
        return rcAmount;
    }

    public void setRcAmount(BigDecimal rcAmount) {
        this.rcAmount = rcAmount;
    }
}
