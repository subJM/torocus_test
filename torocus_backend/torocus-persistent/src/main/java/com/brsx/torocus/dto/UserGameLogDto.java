package com.brsx.torocus.dto;

import com.brsx.torocus.model.UserGameLog;

import java.io.Serializable;
import java.math.BigDecimal;

public class UserGameLogDto extends UserGameLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private int selfCreate;
    
    private BigDecimal winAmount;

    public int getSelfCreate() {
        return selfCreate;
    }

    public void setSelfCreate(int selfCreate) {
        this.selfCreate = selfCreate;
    }

	public BigDecimal getWinAmount() {
		return winAmount;
	}

	public void setWinAmount(BigDecimal winAmount) {
		this.winAmount = winAmount;
	}
    
    
}
