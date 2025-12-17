package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户钱包表流水
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "UserWalletLog", description="用户钱包表流水")
public class UserWalletLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 类型: recharge 充值  withdraw 提现  sendredpackets发红包  rcredpackets领红包  rebatewithdraw返利提现  rtredpackets退回红包 claimout  赔付  claimin  赔付受益 cyclerebatein群周期返利 cyclerebateout 群主周期返利
	 */
	@ApiModelProperty(value="类型: recharge 充值  withdraw 提现  sendredpackets发红包  rcredpackets领红包  rebatewithdraw返利提现  rtredpackets退回红包 claimout  赔付  claimin  赔付受益 cyclerebatein群周期返利 cyclerebateout 群主周期返利", name="type")
	private String type;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="uid")
	private Long uid;
	/**
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 余额
	 */
	@ApiModelProperty(value="余额", name="balance")
	private BigDecimal balance;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="created")
	private Date created;
	/**
	 * 币种类型
	 */
	@ApiModelProperty(value="币种类型", name="bitType")
	private String bitType;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="是否增加", name="isAdds")
	private Integer isAdds;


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
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public BigDecimal getBalance() {
		return balance;
	}
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}

	public String getBitType() {
		return bitType;
	}

	public void setBitType(String bitType) {
		this.bitType = bitType;
	}

	public Integer getIsAdds() {
		return isAdds;
	}

	public void setIsAdds(Integer isAdds) {
		this.isAdds = isAdds;
	}
}
