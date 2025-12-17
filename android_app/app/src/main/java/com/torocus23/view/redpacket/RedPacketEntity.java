package com.torocus23.view.redpacket;

/**
 * @description: 红包
 */

public class RedPacketEntity{
    public String type;
    public String logId;
    public String remark;
    public String uid;
    boolean isExpire;

    public RedPacketEntity(String type, String logId, String remark,String uid,boolean isExpire) {
        this.type = type;
        this.logId = logId;
        this.remark = remark;
        this.uid = uid;
        this.isExpire = isExpire;
    }
}
