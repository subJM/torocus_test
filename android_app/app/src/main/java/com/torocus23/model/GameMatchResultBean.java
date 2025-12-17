package com.torocus23.model;

import java.io.Serializable;

public class GameMatchResultBean implements Serializable {
    private String result;
    private String userHead;
    private String rivalHead;
    private String userBeforeScore;
    private String rivalBeforeScore;
    private String userAfterScore;
    private String rivalAfterScore;
    private String rivalWinAmount;
    private String userWinAmount;

    public String getRivalWinAmount() {
        return rivalWinAmount;
    }

    public void setRivalWinAmount(String rivalWinAmount) {
        this.rivalWinAmount = rivalWinAmount;
    }

    public String getUserWinAmount() {
        return userWinAmount;
    }

    public void setUserWinAmount(String userWinAmount) {
        this.userWinAmount = userWinAmount;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getUserHead() {
        return userHead;
    }

    public void setUserHead(String userHead) {
        this.userHead = userHead;
    }

    public String getRivalHead() {
        return rivalHead;
    }

    public void setRivalHead(String rivalHead) {
        this.rivalHead = rivalHead;
    }

    public String getUserBeforeScore() {
        return userBeforeScore;
    }

    public void setUserBeforeScore(String userBeforeScore) {
        this.userBeforeScore = userBeforeScore;
    }

    public String getRivalBeforeScore() {
        return rivalBeforeScore;
    }

    public void setRivalBeforeScore(String rivalBeforeScore) {
        this.rivalBeforeScore = rivalBeforeScore;
    }

    public String getUserAfterScore() {
        return userAfterScore;
    }

    public void setUserAfterScore(String userAfterScore) {
        this.userAfterScore = userAfterScore;
    }

    public String getRivalAfterScore() {
        return rivalAfterScore;
    }

    public void setRivalAfterScore(String rivalAfterScore) {
        this.rivalAfterScore = rivalAfterScore;
    }
}
