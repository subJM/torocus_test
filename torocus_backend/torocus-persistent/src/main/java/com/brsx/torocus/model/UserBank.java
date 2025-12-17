package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户绑定银行卡表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "UserBank", description="用户绑定银行卡表")
public class UserBank implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="uid")
	private Long uid;
	/**
	 * 持卡人
	 */
	@ApiModelProperty(value="持卡人", name="uname")
	private String uname;
	/**
	 * 卡号
	 */
	@ApiModelProperty(value="卡号", name="cardno")
	private String cardno;
	/**
	 * 开户行
	 */
	@ApiModelProperty(value="开户行", name="bank")
	private String bank;
	/**
	 * 开户行代码(预留)
	 */
	@ApiModelProperty(value="开户行代码(预留)", name="bankcode")
	private String bankcode;
	/**
	 * 预留手机
	 */
	@ApiModelProperty(value="预留手机", name="phone")
	private String phone;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="created")
	private Date created;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="modifyed")
	private Date modifyed;

	private String phoneStr;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public String getUname() {
		return uname;
	}
	public void setUname(String uname) {
		this.uname = uname;
	}
	public String getCardno() {
		return cardno;
	}
	public void setCardno(String cardno) {
		this.cardno = cardno;
	}
	public String getBank() {
		return bank;
	}
	public void setBank(String bank) {
		this.bank = bank;
	}
	public String getBankcode() {
		return bankcode;
	}
	public void setBankcode(String bankcode) {
		this.bankcode = bankcode;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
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
