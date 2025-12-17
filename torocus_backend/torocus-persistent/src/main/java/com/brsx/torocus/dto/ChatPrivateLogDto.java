package com.brsx.torocus.dto;

import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.model.RedPacketsPrivate;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName: ChatPrivateLogDto
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 17:06
 * @Description:
 */
public class ChatPrivateLogDto extends PrivateMsg implements Serializable {
	private static final long serialVersionUID = 4502033838619318438L;
	private int msgNum;

	private String bigType;

	private String friendNote;

	private String friendNickname;

	private String headUrl;

	private RedPacketsPrivate redPacketsPrivate;

	private Long gameLogId;

	private BigDecimal depositAmount;

	private Integer gameStatus;

	private String gameName;
	
	private Long interval;

	public RedPacketsPrivate getRedPacketsPrivate() {
		return redPacketsPrivate;
	}

	public void setRedPacketsPrivate(RedPacketsPrivate redPacketsPrivate) {
		this.redPacketsPrivate = redPacketsPrivate;
	}

	public int getMsgNum() {
		return msgNum;
	}

	public void setMsgNum(int msgNum) {
		this.msgNum = msgNum;
	}

	public String getBigType() {
		return bigType;
	}

	public void setBigType(String bigType) {
		this.bigType = bigType;
	}

	public String getFriendNote() {
		return friendNote;
	}

	public void setFriendNote(String friendNote) {
		this.friendNote = friendNote;
	}

	public String getFriendNickname() {
		return friendNickname;
	}

	public void setFriendNickname(String friendNickname) {
		this.friendNickname = friendNickname;
	}

	public String getHeadUrl() {
		return headUrl;
	}

	public void setHeadUrl(String headUrl) {
		this.headUrl = headUrl;
	}

	public Long getGameLogId() {
		return gameLogId;
	}

	public void setGameLogId(Long gameLogId) {
		this.gameLogId = gameLogId;
	}

	public BigDecimal getDepositAmount() {
		return depositAmount;
	}

	public void setDepositAmount(BigDecimal depositAmount) {
		this.depositAmount = depositAmount;
	}

	public Integer getGameStatus() {
		return gameStatus;
	}

	public void setGameStatus(Integer gameStatus) {
		this.gameStatus = gameStatus;
	}

	public String getGameName() {
		return gameName;
	}

	public void setGameName(String gameName) {
		this.gameName = gameName;
	}

	public Long getInterval() {
		return interval;
	}

	public void setInterval(Long interval) {
		this.interval = interval;
	}
	
	
}
