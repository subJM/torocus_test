package com.brsx.torocus.dto;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName: OutGameOglBillDto
 * @Author: yl
 * @CreateTime: 2020/12/4 0004 18:13
 * @Description: //TODO
 * @Version: 1.0
 */
public class OutGameOglBillDto {
    /**
     *
     */
    @ApiModelProperty(value="", name="id")
    private Long id;
    /**
     * 发起人id
     */
    @ApiModelProperty(value="发起人id", name="startUid")
    private Long startUid;
    /**
     * 押金
     */
    @ApiModelProperty(value="押金", name="depositAmount")
    private BigDecimal depositAmount;
    /**
     * 开始时间
     */
    @ApiModelProperty(value="开始时间", name="startTime")
    private Date startTime;
    /**
     * 结束时间
     */
    @ApiModelProperty(value="结束时间", name="endTime")
    private Date endTime;
    /**
     * 状态
     */
    @ApiModelProperty(value="状态", name="status")
    private Integer status;
    /**
     * 游戏名称
     */
    @ApiModelProperty(value="游戏名称", name="gameName")
    private String gameName;
    private BigDecimal winAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStartUid() {
        return startUid;
    }

    public void setStartUid(Long startUid) {
        this.startUid = startUid;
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

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public BigDecimal getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(BigDecimal winAmount) {
        this.winAmount = winAmount;
    }
}
