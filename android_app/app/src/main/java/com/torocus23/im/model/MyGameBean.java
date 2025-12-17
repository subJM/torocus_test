package com.torocus23.im.model;

public class MyGameBean {

    /**
     * id : 2
     * msgId : 484
     * startUid : 12
     * recUid : 13
     * depositAmount : 10.0
     * startTime : null
     * endTime : null
     * title : null
     * startUidScore : null
     * recUidScore : null
     * winUid : null
     * lossUid : null
     * status : 0
     * gameName : elsfk
     */

    private String id;
    private int msgId;
    private int startUid;
    private String recUid;
    private String depositAmount;
    private long startTime;
    private long endTime;
    private String title;
    private String startUidScore;
    private String recUidScore;
    private String winUid;
    private String lossUid;
    private int status;
    private String gameName;
    private String winAmount;
    private String bitAmount;
    private long  created;

    public String getBitAmount() {
        return bitAmount;
    }

    public void setBitAmount(String bitAmount) {
        this.bitAmount = bitAmount;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getMsgId() {
        return msgId;
    }

    public void setMsgId(int msgId) {
        this.msgId = msgId;
    }

    public int getStartUid() {
        return startUid;
    }

    public void setStartUid(int startUid) {
        this.startUid = startUid;
    }

    public String getRecUid() {
        return recUid;
    }

    public void setRecUid(String recUid) {
        this.recUid = recUid;
    }

    public String getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(String depositAmount) {
        this.depositAmount = depositAmount;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStartUidScore() {
        return startUidScore;
    }

    public void setStartUidScore(String startUidScore) {
        this.startUidScore = startUidScore;
    }

    public String getRecUidScore() {
        return recUidScore;
    }

    public void setRecUidScore(String recUidScore) {
        this.recUidScore = recUidScore;
    }

    public String getWinUid() {
        return winUid;
    }

    public void setWinUid(String winUid) {
        this.winUid = winUid;
    }

    public String getLossUid() {
        return lossUid;
    }

    public void setLossUid(String lossUid) {
        this.lossUid = lossUid;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(String winAmount) {
        this.winAmount = winAmount;
    }
}

