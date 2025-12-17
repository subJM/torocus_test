package com.brsx.torocus.dto;

import com.alibaba.excel.annotation.ExcelProperty;

import java.io.Serializable;

/**
 * 交易记录导出DTO
 */
public class ExportWalletBittsLogDto implements Serializable {

    @ExcelProperty(value = "电话号码", index = 1)
    private Long phone;
    @ExcelProperty(value = "状态", index = 2)
    private String inoutType;
    @ExcelProperty(value = "地址", index = 3)
    private String addr;
    @ExcelProperty(value = "币种", index = 4)
    private String bitName;
    @ExcelProperty(value = "金额", index = 5)
    private String bitAmount;
    @ExcelProperty(value = "时间", index = 6)
    private String created;

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getInoutType() {
        return inoutType;
    }

    public void setInoutType(String inoutType) {
        this.inoutType = inoutType;
    }

    public String getAddr() {
        return addr;
    }

    public void setAddr(String addr) {
        this.addr = addr;
    }

    public String getBitName() {
        return bitName;
    }

    public void setBitName(String bitName) {
        this.bitName = bitName;
    }

    public String getBitAmount() {
        return bitAmount;
    }

    public void setBitAmount(String bitAmount) {
        this.bitAmount = bitAmount;
    }

    public String getCreated() {
        return created;
    }

    public void setCreated(String created) {
        this.created = created;
    }
}
