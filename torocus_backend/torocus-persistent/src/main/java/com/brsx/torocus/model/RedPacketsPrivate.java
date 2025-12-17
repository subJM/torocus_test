package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 好友红包
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "RedPacketsPrivate", description="好友红包")
public class RedPacketsPrivate implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 聊天记录id
	 */
	@ApiModelProperty(value="聊天记录id", name="chatPrivateLogId")
	private Long chatPrivateLogId;
	/**
	 * 发送人
	 */
	@ApiModelProperty(value="发送人", name="uid")
	private Long uid;
	/**
	 * 接收人
	 */
	@ApiModelProperty(value="接收人", name="ruid")
	private Long ruid;
	/**
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 留言
	 */
	@ApiModelProperty(value="留言", name="message")
	private String message;
	/**
	 * 状态:wait 待领取  receive 已收取  expire 过期
	 */
	@ApiModelProperty(value="状态:wait 待领取  receive 已收取  expire 过期", name="status")
	private String status;
	/**
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间", name="expireTime")
	private Date expireTime;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="created")
	private Date created;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value="修改时间", name="modifyed")
	private Date modifyed;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getChatPrivateLogId() {
		return chatPrivateLogId;
	}
	public void setChatPrivateLogId(Long chatPrivateLogId) {
		this.chatPrivateLogId = chatPrivateLogId;
	}
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public Long getRuid() {
		return ruid;
	}
	public void setRuid(Long ruid) {
		this.ruid = ruid;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Date getExpireTime() {
		return expireTime;
	}
	public void setExpireTime(Date expireTime) {
		this.expireTime = expireTime;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public Date getModifyed() {
		return modifyed;
	}
	public void setModifyed(Date modifyed) {
		this.modifyed = modifyed;
	}

}
