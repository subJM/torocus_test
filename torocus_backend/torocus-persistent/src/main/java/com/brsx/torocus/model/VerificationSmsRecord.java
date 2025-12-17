package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 短信验证码记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "VerificationSmsRecord", description="短信验证码记录表")
public class VerificationSmsRecord implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 类型
	 */
	@ApiModelProperty(value="类型,1手机验证2邮箱验证", name="type")
	private String type;
	/**
	 * 手机号
	 */
	@ApiModelProperty(value="手机号或者邮箱账号", name="account")
	private String account;
	/**
	 * 短信验证码
	 */
	@ApiModelProperty(value="短信验证码", name="msgCode")
	private String msgCode;
	/**
	 * 短信内容
	 */
	@ApiModelProperty(value="短信内容", name="content")
	private String content;
	/**
	 * 状态 0 失效 1 有效
	 */
	@ApiModelProperty(value="状态 0 失效 1 有效", name="status")
	private Integer status;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="gmtCreate")
	private Date gmtCreate;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间", name="gmtModified")
	private Date gmtModified;
	/**
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间", name="expireTime")
	private Date expireTime;


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getMsgCode() {
		return msgCode;
	}

	public void setMsgCode(String msgCode) {
		this.msgCode = msgCode;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getGmtCreate() {
		return gmtCreate;
	}

	public void setGmtCreate(Date gmtCreate) {
		this.gmtCreate = gmtCreate;
	}

	public Date getGmtModified() {
		return gmtModified;
	}

	public void setGmtModified(Date gmtModified) {
		this.gmtModified = gmtModified;
	}

	public Date getExpireTime() {
		return expireTime;
	}

	public void setExpireTime(Date expireTime) {
		this.expireTime = expireTime;
	}
}
