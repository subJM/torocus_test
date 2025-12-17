package com.brsx.torocus.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "SendPrivateRedPacketsVO", description="单聊发红包属性")
public class SendPrivateRedPacketsVO {

	@ApiModelProperty(value="发送人id", name="senderId")
	private Long senderId;

	@ApiModelProperty(value="接收人id", name="recipientId")
	private Long recipientId;

	@ApiModelProperty(value="消息类型", name="msgType")
	private String msgType;

	@ApiModelProperty(value="红包备注", name="msg")
	private String msg;

	@ApiModelProperty(value="红包金额", name="redPacketsAmount")
	private String redPacketsAmount;

	public Long getSenderId() {
		return senderId;
	}

	public void setSenderId(Long senderId) {
		this.senderId = senderId;
	}

	public Long getRecipientId() {
		return recipientId;
	}

	public void setRecipientId(Long recipientId) {
		this.recipientId = recipientId;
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

	public String getRedPacketsAmount() {
		return redPacketsAmount;
	}

	public void setRedPacketsAmount(String redPacketsAmount) {
		this.redPacketsAmount = redPacketsAmount;
	}
}