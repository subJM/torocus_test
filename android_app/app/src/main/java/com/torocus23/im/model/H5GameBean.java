package com.torocus23.im.model;

public class H5GameBean {
    private String source;//来源
    private String myNickName;//我的昵称
    private String myScore;//我的分数
    private String myHeadUrl;//我的头像
    private String friendNickName;//好友昵称
    private String friendHeadUrl;//好友头像
    private String friendScore;//好友分数
    private Long gameEndTime;//游戏结束时间

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getMyNickName() {
        return myNickName;
    }

    public void setMyNickName(String myNickName) {
        this.myNickName = myNickName;
    }

    public String getMyScore() {
        return myScore;
    }

    public void setMyScore(String myScore) {
        this.myScore = myScore;
    }

    public String getMyHeadUrl() {
        return myHeadUrl;
    }

    public void setMyHeadUrl(String myHeadUrl) {
        this.myHeadUrl = myHeadUrl;
    }

    public String getFriendNickName() {
        return friendNickName;
    }

    public void setFriendNickName(String friendNickName) {
        this.friendNickName = friendNickName;
    }

    public String getFriendHeadUrl() {
        return friendHeadUrl;
    }

    public void setFriendHeadUrl(String friendHeadUrl) {
        this.friendHeadUrl = friendHeadUrl;
    }

    public String getFriendScore() {
        return friendScore;
    }

    public void setFriendScore(String friendScore) {
        this.friendScore = friendScore;
    }

    public Long getGameEndTime() {
        return gameEndTime;
    }

    public void setGameEndTime(Long gameEndTime) {
        this.gameEndTime = gameEndTime;
    }
}
