package com.brsx.torocus.dto;

import com.brsx.torocus.model.User;

import java.io.Serializable;

public class UserDto extends User implements Serializable {

    private String gameBalance;

    private String torocusBalance;

    private String rebateBalance;

    private String proceeds;

    public String getGameBalance() {
        return gameBalance;
    }

    public void setGameBalance(String gameBalance) {
        this.gameBalance = gameBalance;
    }

    public String getTorocusBalance() {
        return torocusBalance;
    }

    public void setTorocusBalance(String torocusBalance) {
        this.torocusBalance = torocusBalance;
    }

    public String getRebateBalance() {
        return rebateBalance;
    }

    public void setRebateBalance(String rebateBalance) {
        this.rebateBalance = rebateBalance;
    }

    public String getProceeds() {
        return proceeds;
    }

    public void setProceeds(String proceeds) {
        this.proceeds = proceeds;
    }
}
