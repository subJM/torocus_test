package com.brsx.torocus.dto;


import com.brsx.torocus.model.GroupMsg;
import com.brsx.torocus.model.RedPacketsGroup;

import java.io.Serializable;

public class ChatGroupLogDto extends GroupMsg implements Serializable {

	private static final long serialVersionUID = 2821613259238384651L;

	private int groupMsgNum;

	private String groupName;

	private String headUrl;

	private String bigType;

	private Integer isReceive;

	private String groupType;

	private String senderNote;

	private String senderNickname;

	private RedPacketsGroup redPacketsGroup;

	private int isPush;

	public RedPacketsGroup getRedPacketsGroup() {
		return redPacketsGroup;
	}

	public int getIsPush() {
		return isPush;
	}

	public void setIsPush(int isPush) {
		this.isPush = isPush;
	}

	public void setRedPacketsGroup(RedPacketsGroup redPacketsGroup) {
		this.redPacketsGroup = redPacketsGroup;
	}

	public int getGroupMsgNum() {
		return groupMsgNum;
	}

	public void setGroupMsgNum(int groupMsgNum) {
		this.groupMsgNum = groupMsgNum;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getHeadUrl() {
		return headUrl;
	}

	public void setHeadUrl(String headUrl) {
		this.headUrl = headUrl;
	}

	public String getBigType() {
		return bigType;
	}

	public void setBigType(String bigType) {
		this.bigType = bigType;
	}

	public Integer getIsReceive() {
		return isReceive;
	}

	public void setIsReceive(Integer isReceive) {
		this.isReceive = isReceive;
	}

	public String getGroupType() {
		return groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}

	public String getSenderNote() {
		return senderNote;
	}

	public void setSenderNote(String senderNote) {
		this.senderNote = senderNote;
	}

	public String getSenderNickname() {
		return senderNickname;
	}

	public void setSenderNickname(String senderNickname) {
		this.senderNickname = senderNickname;
	}
}
