package com.brsx.torocus.model;

import java.math.BigDecimal;

public class ComputeInfo {

    private Long uid;

    private BigDecimal bitChangeAmount;

    private BigDecimal rpChangeAmount;

    private BigDecimal gameChangeAmount;

    private BigDecimal currentBitErc20Balance;

    private BigDecimal shouldBitErc20Balance;

    private Boolean isRight;

    public Long getUid() {
        return uid;
    }

    public void setUid(Long uid) {
        this.uid = uid;
    }

    public BigDecimal getBitChangeAmount() {
        return bitChangeAmount;
    }

    public void setBitChangeAmount(BigDecimal bitChangeAmount) {
        this.bitChangeAmount = bitChangeAmount;
    }

    public BigDecimal getRpChangeAmount() {
        return rpChangeAmount;
    }

    public void setRpChangeAmount(BigDecimal rpChangeAmount) {
        this.rpChangeAmount = rpChangeAmount;
    }

    public BigDecimal getGameChangeAmount() {
        return gameChangeAmount;
    }

    public void setGameChangeAmount(BigDecimal gameChangeAmount) {
        this.gameChangeAmount = gameChangeAmount;
    }

    public BigDecimal getCurrentBitErc20Balance() {
        return currentBitErc20Balance;
    }

    public void setCurrentBitErc20Balance(BigDecimal currentBitErc20Balance) {
        this.currentBitErc20Balance = currentBitErc20Balance;
    }

    public BigDecimal getShouldBitErc20Balance() {
        return shouldBitErc20Balance;
    }

    public void setShouldBitErc20Balance(BigDecimal shouldBitErc20Balance) {
        this.shouldBitErc20Balance = shouldBitErc20Balance;
    }

    public Boolean getRight() {
        return isRight;
    }

    public void setRight(Boolean right) {
        isRight = right;
    }
}
