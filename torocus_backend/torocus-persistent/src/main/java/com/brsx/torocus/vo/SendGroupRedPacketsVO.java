package com.brsx.torocus.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "SendGroupRedPacketsVO", description="群聊发红包属性")
public class SendGroupRedPacketsVO {

	@ApiModelProperty(value="发送人id", name="senderId")
	private Long senderId;

	@ApiModelProperty(value="消息类型", name="msgType")
	private String msgType;

	@ApiModelProperty(value="红包备注", name="msg")
	private String msg;

	@ApiModelProperty(value="群id", name="groupId")
	private Long groupId;

	@ApiModelProperty(value="红包金额", name="redPacketsAmount")
	private String redPacketsAmount;

	@ApiModelProperty(value="红包个数", name="redPacketsNum")
	private String redPacketsNum;

	@ApiModelProperty(value="红包类型(luck-手气包,ordinary-普通包,thunder-雷红包)", name="redPacketsType")
	private String redPacketsType;

	@ApiModelProperty(value="雷值", name="thunderValues")
	private String thunderValues;

	@ApiModelProperty(value="赔率", name="redPacketsOdds")
	private String redPacketsOdds;

	public Long getSenderId() {
		return senderId;
	}

	public void setSenderId(Long senderId) {
		this.senderId = senderId;
	}

	public String getMsgType() {
		return msgType;
	}

	public void setMsgType(String msgType) {
		this.msgType = msgType;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Long getGroupId() {
		return groupId;
	}

	public void setGroupId(Long groupId) {
		this.groupId = groupId;
	}

	public String getRedPacketsAmount() {
		return redPacketsAmount;
	}

	public void setRedPacketsAmount(String redPacketsAmount) {
		this.redPacketsAmount = redPacketsAmount;
	}

	public String getRedPacketsNum() {
		return redPacketsNum;
	}

	public void setRedPacketsNum(String redPacketsNum) {
		this.redPacketsNum = redPacketsNum;
	}

	public String getRedPacketsType() {
		return redPacketsType;
	}

	public void setRedPacketsType(String redPacketsType) {
		this.redPacketsType = redPacketsType;
	}

	public String getThunderValues() {
		return thunderValues;
	}

	public void setThunderValues(String thunderValues) {
		this.thunderValues = thunderValues;
	}

	public String getRedPacketsOdds() {
		return redPacketsOdds;
	}

	public void setRedPacketsOdds(String redPacketsOdds) {
		this.redPacketsOdds = redPacketsOdds;
	}
}