package com.brsx.torocus.dto;

import com.brsx.torocus.model.User;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName: UserWalletDto
 * @Author: yl
 * @CreateTime: 2020/8/6 0006 17:42
 * @Description:
 */
public class UserWalletDto extends User implements Serializable {
    private static final long serialVersionUID = 8640874366911185933L;

    private BigDecimal balance;

    private String bitTorocusTrc20;

    private String bitEth;

    private String bitBtc;

    private String bitUsdtErc20;

    private String bitTorocusTrc20Addr;

    private String bitTorocusErc20;

    private String bitTorocusErc20Addr;

    private String bitEthAddr;

    private String bitBtcAddr;

    private String bitUsdtErc20Addr;
    
    private String bitTrx;
    
    private String bitTrxAddr;
    
    private String bitBnb;
    
    private String bitBnbAddr;
    
    private String bitSol;
    
    private String bitSolAddr;
    /**
     * torocus转출总和
     */
    private BigDecimal totalOutAmount;

    private String phoneStr;

    public String getBitTorocusErc20() {
        return bitTorocusErc20;
    }

    public void setBitTorocusErc20(String bitTorocusErc20) {
        this.bitTorocusErc20 = bitTorocusErc20;
    }

    public String getBitTorocusErc20Addr() {
        return bitTorocusErc20Addr;
    }

    public void setBitTorocusErc20Addr(String bitTorocusErc20Addr) {
        this.bitTorocusErc20Addr = bitTorocusErc20Addr;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getBitTorocusTrc20() {
        return bitTorocusTrc20;
    }

    public void setBitTorocusTrc20(String bitTorocusTrc20) {
        this.bitTorocusTrc20 = bitTorocusTrc20;
    }

    public String getBitTorocusTrc20Addr() {
        return bitTorocusTrc20Addr;
    }

    public void setBitTorocusTrc20Addr(String bitTorocusTrc20Addr) {
        this.bitTorocusTrc20Addr = bitTorocusTrc20Addr;
    }

    public String getBitEth() {
        return bitEth;
    }

    public void setBitEth(String bitEth) {
        this.bitEth = bitEth;
    }

    public String getBitBtc() {
        return bitBtc;
    }

    public void setBitBtc(String bitBtc) {
        this.bitBtc = bitBtc;
    }

    public String getBitUsdtErc20() {
        return bitUsdtErc20;
    }

    public void setBitUsdtErc20(String bitUsdtErc20) {
        this.bitUsdtErc20 = bitUsdtErc20;
    }

    public String getBitEthAddr() {
        return bitEthAddr;
    }

    public void setBitEthAddr(String bitEthAddr) {
        this.bitEthAddr = bitEthAddr;
    }

    public String getBitBtcAddr() {
        return bitBtcAddr;
    }

    public void setBitBtcAddr(String bitBtcAddr) {
        this.bitBtcAddr = bitBtcAddr;
    }

    public String getBitUsdtErc20Addr() {
        return bitUsdtErc20Addr;
    }

    public void setBitUsdtErc20Addr(String bitUsdtErc20Addr) {
        this.bitUsdtErc20Addr = bitUsdtErc20Addr;
    }

    public BigDecimal getTotalOutAmount() {
        return totalOutAmount;
    }

    public void setTotalOutAmount(BigDecimal totalOutAmount) {
        this.totalOutAmount = totalOutAmount;
    }

    public String getPhoneStr() {
        return phoneStr;
    }

    public void setPhoneStr(String phoneStr) {
        this.phoneStr = phoneStr;
    }

    public String getBitTrx() {
        return bitTrx;
    }

    public void setBitTrx(String bitTrx) {
        this.bitTrx = bitTrx;
    }

    public String getBitTrxAddr() {
        return bitTrxAddr;
    }

    public void setBitTrxAddr(String bitTrxAddr) {
        this.bitTrxAddr = bitTrxAddr;
    }

    public String getBitBnb() {
        return bitBnb;
    }

    public void setBitBnb(String bitBnb) {
        this.bitBnb = bitBnb;
    }

    public String getBitBnbAddr() {
        return bitBnbAddr;
    }

    public void setBitBnbAddr(String bitBnbAddr) {
        this.bitBnbAddr = bitBnbAddr;
    }

    public String getBitSol() {
        return bitSol;
    }

    public void setBitSol(String bitSol) {
        this.bitSol = bitSol;
    }

    public String getBitSolAddr() {
        return bitSolAddr;
    }

    public void setBitSolAddr(String bitSolAddr) {
        this.bitSolAddr = bitSolAddr;
    }
}
