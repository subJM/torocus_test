package com.torocus23.model;

import java.io.Serializable;

public class RandomMatchBean implements Serializable {
    private String head;
    private String gameLogId;
    private Long startTime;
    private Long endTime;

    public String getHead() {
        return head;
    }

    public void setHead(String head) {
        this.head = head;
    }


    public String getGameLogId() {
        return gameLogId;
    }

    public void setGameLogId(String gameLogId) {
        this.gameLogId = gameLogId;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
        this.endTime = endTime;
    }
}
