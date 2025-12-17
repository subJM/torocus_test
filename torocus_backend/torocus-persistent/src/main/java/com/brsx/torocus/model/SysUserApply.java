package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代理添加申请表
 *
 * @author yl
 * @email 1576492213@qq.com
 * @date 2020-11-02 12:16:22
 */
@ApiModel(value = "SysUserApply", description = "代理添加申请表")
public class SysUserApply implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id", name = "id")
    private Long id;
    /**
     * 二级代理用户ID
     */
    @ApiModelProperty(value = "二级代理用户ID", name = "sysUserId")
    private Long sysUserId;
    /**
     * 1 申请1级代理  2 申请二级代理
     */
    @ApiModelProperty(value = "2 申请1级代理  3 申请二级代理", name = "applyType")
    private Integer applyType;
    /**
     * 申请手机
     */
    @ApiModelProperty(value = "申请手机", name = "applyPhone")
    private String applyPhone;
    /**
     * 申请昵称
     */
    @ApiModelProperty(value = "申请昵称", name = "applyNickname")
    private String applyNickname;
    /**
     * 申请人
     */
    @ApiModelProperty(value = "申请人", name = "operator")
    private String operator;
    /**
     * 申请人姓名
     */
    @ApiModelProperty(value = "申请人姓名", name = "operatorName")
    private String operatorName;
    /**
     * 审核操作人
     */
    @ApiModelProperty(value = "审核操作人", name = "auditOperator")
    private String auditOperator;
    /**
     * 审核操作人姓名
     */
    @ApiModelProperty(value = "审核操作人姓名", name = "auditOperatorName")
    private String auditOperatorName;
    /**
     * 审核备注
     */
    @ApiModelProperty(value = "审核备注", name = "auditRemark")
    private String auditRemark;
    /**
     * 审核时间
     */
    @ApiModelProperty(value = "审核时间", name = "auditTime")
    private Date auditTime;
    /**
     * 状态:0禁用 1 正常(通过)  2 待审核     3驳回
     */
    @ApiModelProperty(value = "状态:0禁用 1 正常(通过)  2 待审核     3驳回", name = "status")
    private Integer status;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间", name = "gmtCreate")
    private Date gmtCreate;
    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间", name = "gmtModified")
    private Date gmtModified;
    /**
     * 提成比例
     */
    @ApiModelProperty(value = "提成比例", name = "rebateRate")
    private BigDecimal rebateRate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getApplyType() {
        return applyType;
    }

    public void setApplyType(Integer applyType) {
        this.applyType = applyType;
    }

    public String getApplyPhone() {
        return applyPhone;
    }

    public void setApplyPhone(String applyPhone) {
        this.applyPhone = applyPhone;
    }

    public String getApplyNickname() {
        return applyNickname;
    }

    public void setApplyNickname(String applyNickname) {
        this.applyNickname = applyNickname;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getAuditOperator() {
        return auditOperator;
    }

    public void setAuditOperator(String auditOperator) {
        this.auditOperator = auditOperator;
    }

    public String getAuditOperatorName() {
        return auditOperatorName;
    }

    public void setAuditOperatorName(String auditOperatorName) {
        this.auditOperatorName = auditOperatorName;
    }

    public String getAuditRemark() {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public BigDecimal getRebateRate() {
        return rebateRate;
    }

    public void setRebateRate(BigDecimal rebateRate) {
        this.rebateRate = rebateRate;
    }

    public Long getSysUserId() {
        return sysUserId;
    }

    public void setSysUserId(Long sysUserId) {
        this.sysUserId = sysUserId;
    }
}
