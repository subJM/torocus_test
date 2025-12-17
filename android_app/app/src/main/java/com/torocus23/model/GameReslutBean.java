package com.torocus23.model;

import java.io.Serializable;

public class GameReslutBean implements Serializable {
    private String result;
    private String winAmount;
    private String recScore;
    private String starScore;

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(String winAmount) {
        this.winAmount = winAmount;
    }

    public String getRecScore() {
        return recScore;
    }

    public void setRecScore(String recScore) {
        this.recScore = recScore;
    }

    public String getStarScore() {
        return starScore;
    }

    public void setStarScore(String starScore) {
        this.starScore = starScore;
    }
}
