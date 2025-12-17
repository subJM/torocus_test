package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 比特币归集矿工费日志
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-09 09:40:57
 */
@ApiModel(value = "UserWalletBitGjkgfLog", description="比特币归集矿工费日志")
public class UserWalletBitGjkgfLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="uid")
	private Long uid;
	/**
	 * 币种名称
	 */
	@ApiModelProperty(value="币种名称", name="bitName")
	private String bitName;
	/**
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 发送方
	 */
	@ApiModelProperty(value="发送方", name="from")
	private String from;
	/**
	 * 接收方
	 */
	@ApiModelProperty(value="接收方", name="to")
	private String to;
	/**
	 * 交易hash值
	 */
	@ApiModelProperty(value="交易hash值", name="hash")
	private String hash;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="status")
	private String status;
	/**
	 * 返回信息
	 */
	@ApiModelProperty(value="返回信息", name="respinfo")
	private String respinfo;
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
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public String getBitName() {
		return bitName;
	}
	public void setBitName(String bitName) {
		this.bitName = bitName;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getFrom() {
		return from;
	}
	public void setFrom(String from) {
		this.from = from;
	}
	public String getTo() {
		return to;
	}
	public void setTo(String to) {
		this.to = to;
	}
	public String getHash() {
		return hash;
	}
	public void setHash(String hash) {
		this.hash = hash;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getRespinfo() {
		return respinfo;
	}
	public void setRespinfo(String respinfo) {
		this.respinfo = respinfo;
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
