package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户钱包比特币转账日志
 *
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:41
 */
@ApiModel(value = "UserWalletBittsLog", description = "用户钱包比特币转账日志")
public class UserWalletBittsLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @ApiModelProperty(value = "", name = "id")
    private Long id;
    /**
     * 转出id
     */
    @ApiModelProperty(value = "转出id", name = "fromUid")
    private Long fromUid;
    /**
     * 转入id
     */
    @ApiModelProperty(value = "转入id", name = "toUid")
    private Long toUid;
    /**
     * 币种名称
     */
    @ApiModelProperty(value = "币种名称", name = "bitName")
    private String bitName;
    /**
     * 金额
     */
    @ApiModelProperty(value = "金额", name = "bitAmount")
    private BigDecimal bitAmount;

    private String amount;
    /**
     * 服务费金额
     */
    @ApiModelProperty(value = "服务费金额", name = "serviceAmount")
    private BigDecimal serviceAmount;
    /**
     * 转出地址
     */
    @ApiModelProperty(value = "转出地址", name = "fromAddr")
    private String fromAddr;
    /**
     * 转入地址
     */
    @ApiModelProperty(value = "转入地址", name = "toAddr")
    private String toAddr;
    /**
     * 服务费收取地址
     */
    @ApiModelProperty(value = "服务费收取地址", name = "serviceAddr")
    private String serviceAddr;

    /**
     * 服务费收取地址
     */
    @ApiModelProperty(value = "备注", name = "remark")
    private String remark;

    /**
     * 服务费收取地址
     */
    @ApiModelProperty(value = "状态", name = "status")
    private String status;

    private String inoutType;

    private String hash;

    private String type;

    private String gjstatus;

    /**
     *
     */
    @ApiModelProperty(value = "", name = "created")
    private Date created;
    /**
     *
     */
    @ApiModelProperty(value = "", name = "modifyed")
    private Date modifyed;

    /**
     * 后台显示电话
     */
    private Long phone;
    private String phoneStr;
    private String addr; // 后台显示地址

    /**
     * 矿工费金额
     */
    private BigDecimal kgfAmount;
    /**
     * 最终金额
     */
    private BigDecimal finalAmount;

    public String getPhoneStr() {
        return phoneStr;
    }

    public void setPhoneStr(String phoneStr) {
        this.phoneStr = phoneStr;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFromUid() {
        return fromUid;
    }

    public void setFromUid(Long fromUid) {
        this.fromUid = fromUid;
    }

    public Long getToUid() {
        return toUid;
    }

    public void setToUid(Long toUid) {
        this.toUid = toUid;
    }

    public String getBitName() {
        return bitName;
    }

    public void setBitName(String bitName) {
        this.bitName = bitName;
    }

    public BigDecimal getBitAmount() {
        return bitAmount;
    }

    public void setBitAmount(BigDecimal bitAmount) {
        this.bitAmount = bitAmount;
    }

    public BigDecimal getServiceAmount() {
        return serviceAmount;
    }

    public void setServiceAmount(BigDecimal serviceAmount) {
        this.serviceAmount = serviceAmount;
    }

    public String getFromAddr() {
        return fromAddr;
    }

    public void setFromAddr(String fromAddr) {
        this.fromAddr = fromAddr;
    }

    public String getToAddr() {
        return toAddr;
    }

    public void setToAddr(String toAddr) {
        this.toAddr = toAddr;
    }

    public String getServiceAddr() {
        return serviceAddr;
    }

    public void setServiceAddr(String serviceAddr) {
        this.serviceAddr = serviceAddr;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInoutType() {
        return inoutType;
    }

    public void setInoutType(String inoutType) {
        this.inoutType = inoutType;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getGjstatus() {
        return gjstatus;
    }

    public void setGjstatus(String gjstatus) {
        this.gjstatus = gjstatus;
    }

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getAddr() {
        return addr;
    }

    public void setAddr(String addr) {
        this.addr = addr;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public BigDecimal getKgfAmount() {
        return kgfAmount;
    }

    public void setKgfAmount(BigDecimal kgfAmount) {
        this.kgfAmount = kgfAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }
}
