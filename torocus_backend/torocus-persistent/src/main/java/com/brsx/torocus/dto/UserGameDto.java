package com.brsx.torocus.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @autor: yl
 * @date: 2020/9/28 002816:29
 * @Description //TODO
 */
public class UserGameDto implements Serializable {

    private static final long serialVersionUID = -8513729643938818117L;
    /**
     *
     */
    @ApiModelProperty(value = "id", name = "id")
    private Long id;
    /**
     * 押金
     */
    @ApiModelProperty(value = "押金", name = "depositAmount")
    private BigDecimal depositAmount;
    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", name = "startTime")
    private Date startTime;
    /**
     * 赢家id
     */
    @ApiModelProperty(value = "赢家", name = "winMan")
    private String winMan;
    /**
     * 赢家id
     */
    @ApiModelProperty(value = "发起人", name = "startMan")
    private String startMan;
    /**
     * 赢家id
     */
    @ApiModelProperty(value = "参与人", name = "joinMan")
    private String joinMan;
    /**
     * 游戏名称
     */
    @ApiModelProperty(value = "游戏名称", name = "gameName")
    private String gameName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public String getWinMan() {
        return winMan;
    }

    public void setWinMan(String winMan) {
        this.winMan = winMan;
    }

    public String getStartMan() {
        return startMan;
    }

    public void setStartMan(String startMan) {
        this.startMan = startMan;
    }

    public String getJoinMan() {
        return joinMan;
    }

    public void setJoinMan(String joinMan) {
        this.joinMan = joinMan;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }
}
