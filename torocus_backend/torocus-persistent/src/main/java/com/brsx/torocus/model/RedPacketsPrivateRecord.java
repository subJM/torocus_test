package com.brsx.torocus.model;

import java.util.Date;

public class RedPacketsPrivateRecord {

    /**
     * 发送人手机码号
     */
    private String uPhone;

    /**
     * 接收人手机码号
     */
    private String ruPhone;

    /**
     * 领取状态
     */
    private String status;

    /**
     * 红包金额
     */
    private String amount;

    /**
     * 红包发放时间
     */
    private Date createdTime;

    /**
     * 红包领取时间
     */
    private Date modifyedTime;

    public String getuPhone() {
        return uPhone;
    }

    public void setuPhone(String uPhone) {
        this.uPhone = uPhone;
    }

    public String getRuPhone() {
        return ruPhone;
    }

    public void setRuPhone(String ruPhone) {
        this.ruPhone = ruPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public Date getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
    }

    public Date getModifyedTime() {
        return modifyedTime;
    }

    public void setModifyedTime(Date modifyedTime) {
        this.modifyedTime = modifyedTime;
    }
}
