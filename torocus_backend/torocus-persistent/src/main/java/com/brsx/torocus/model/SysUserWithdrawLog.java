package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 
 * 
 * @author A porter
 * @email A porter
 * @date 2021-01-12 16:40:07
 */
@ApiModel(value = "SysUserWithdrawLog", description="")
public class SysUserWithdrawLog implements Serializable {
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
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 状态:0失败1成功
	 */
	@ApiModelProperty(value="状态:0失败1成功", name="status")
	private Integer status;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="created")
	private Date created;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value="修改时间", name="modified")
	private Date modified;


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
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public Date getModified() {
		return modified;
	}
	public void setModified(Date modified) {
		this.modified = modified;
	}

}
