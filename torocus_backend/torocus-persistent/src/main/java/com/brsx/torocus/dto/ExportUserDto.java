package com.brsx.torocus.dto;

import com.alibaba.excel.annotation.ExcelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @autor: yl
 * @date: 2020/9/28 002811:07
 * @Description //TODO 用户导出DTO
 */
public class ExportUserDto implements Serializable {

    private static final long serialVersionUID = 1745562969603805550L;
    @ExcelProperty(value = "ID", index = 1)
    private Long id;
    @ExcelProperty(value = "昵称", index = 2)
    private String nickName;
    @ExcelProperty(value = "手机号", index = 3)
    private Long phone;
    @ExcelProperty(value = "电子邮箱", index = 4)
    private String email;
    @ExcelProperty(value = "ETH", index = 5)
    private BigDecimal bitEth;
    @ExcelProperty(value = "ETH地址", index = 6)
    private String bitEthAddr;
    @ExcelProperty(value = "Torocus", index = 7)
    private BigDecimal bitTorocusTrc20;
    @ExcelProperty(value = "Torocus地址", index = 8)
    private String bitTorocusTrc20Addr;
    @ExcelProperty(value = "USDT", index = 9)
    private BigDecimal bitUsdtErc20;
    @ExcelProperty(value = "USDT地址", index = 10)
    private String bitUsdtErc20Addr;
    @ExcelProperty(value = "BTC", index = 11)
    private BigDecimal bitBtc;
    @ExcelProperty(value = "BTC地址", index = 12)
    private String bitBtcAddr;
    @ExcelProperty(value = "创建时间", index = 13)
    private Date created;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Long getPhone() {
        return phone;
    }

    public void setPhone(Long phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getBitEth() {
        return bitEth;
    }

    public void setBitEth(BigDecimal bitEth) {
        this.bitEth = bitEth;
    }

    public String getBitEthAddr() {
        return bitEthAddr;
    }

    public void setBitEthAddr(String bitEthAddr) {
        this.bitEthAddr = bitEthAddr;
    }

    public BigDecimal getBitTorocusTrc20() {
        return bitTorocusTrc20;
    }

    public void setBitTorocusTrc20(BigDecimal bitTorocusTrc20) {
        this.bitTorocusTrc20 = bitTorocusTrc20;
    }

    public String getBitTorocusTrc20Addr() {
        return bitTorocusTrc20Addr;
    }

    public void setBitTorocusTrc20Addr(String bitTorocusTrc20Addr) {
        this.bitTorocusTrc20Addr = bitTorocusTrc20Addr;
    }

    public BigDecimal getBitUsdtErc20() {
        return bitUsdtErc20;
    }

    public void setBitUsdtErc20(BigDecimal bitUsdtErc20) {
        this.bitUsdtErc20 = bitUsdtErc20;
    }

    public String getBitUsdtErc20Addr() {
        return bitUsdtErc20Addr;
    }

    public void setBitUsdtErc20Addr(String bitUsdtErc20Addr) {
        this.bitUsdtErc20Addr = bitUsdtErc20Addr;
    }

    public BigDecimal getBitBtc() {
        return bitBtc;
    }

    public void setBitBtc(BigDecimal bitBtc) {
        this.bitBtc = bitBtc;
    }

    public String getBitBtcAddr() {
        return bitBtcAddr;
    }

    public void setBitBtcAddr(String bitBtcAddr) {
        this.bitBtcAddr = bitBtcAddr;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }
}
