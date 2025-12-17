package com.torocus23.im.model;

public class MsgGameBean {


    /**
     * id : 12
     * msgId : 27
     * startUid : 3
     * recUid : 2
     * depositAmount : 10.0
     * startTime : 1598776297000
     * endTime : 1598776897000
     * title : null
     * startUidScore : null
     * recUidScore : null
     * winUid : null
     * lossUid : null
     * status : 1
     * gameName : elsfk
     */

    private String id;
    private String msgId;
    private String startUid;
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
    private Long interval;


    private String gameLogId;
    private int gameStatus;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMsgId() {
        return msgId;
    }

    public void setMsgId(String msgId) {
        this.msgId = msgId;
    }

    public String getStartUid() {
        return startUid;
    }

    public void setStartUid(String startUid) {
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

    public Object getTitle() {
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

    public String getGameLogId() {
        return gameLogId;
    }

    public void setGameLogId(String gameLogId) {
        this.gameLogId = gameLogId;
    }

    public int getGameStatus() {
        return gameStatus;
    }

    public void setGameStatus(int gameStatus) {
        this.gameStatus = gameStatus;
    }

    public Long getInterval() {
        return interval;
    }

    public void setInterval(Long interval) {
        this.interval = interval;
    }
}
