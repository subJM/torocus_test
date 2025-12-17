package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群红包明细
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "RedPacketsGroupDetail", description="群红包明细")
public class RedPacketsGroupDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * receive 领取  return 退回 
	 */
	@ApiModelProperty(value="receive 领取  return 退回 ", name="type")
	private String type;
	/**
	 * 红包id
	 */
	@ApiModelProperty(value="红包id", name="redPacketsGroupId")
	private Long redPacketsGroupId;
	/**
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 领取人
	 */
	@ApiModelProperty(value="领取人", name="ruid")
	private Long ruid;
	/**
	 * 中的雷值(当踩雷时候才有值)
	 */
	@ApiModelProperty(value="中的雷值(当踩雷时候才有值)", name="thunderValue")
	private String thunderValue;
	/**
	 * 是否踩雷 0否  1是
	 */
	@ApiModelProperty(value="是否踩雷 0否  1是", name="isStepOnThunder")
	private Integer isStepOnThunder;
	/**
	 * 赔付金额  默认0元
	 */
	@ApiModelProperty(value="赔付金额  默认0元", name="oddsAmount")
	private BigDecimal oddsAmount;
	/**
	 * 待结算 wait 成功 sucess  失败  fail 
	 */
	@ApiModelProperty(value="待结算 wait 成功 sucess  失败  fail ", name="status")
	private String status;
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
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public Long getRedPacketsGroupId() {
		return redPacketsGroupId;
	}
	public void setRedPacketsGroupId(Long redPacketsGroupId) {
		this.redPacketsGroupId = redPacketsGroupId;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public Long getRuid() {
		return ruid;
	}
	public void setRuid(Long ruid) {
		this.ruid = ruid;
	}
	public String getThunderValue() {
		return thunderValue;
	}
	public void setThunderValue(String thunderValue) {
		this.thunderValue = thunderValue;
	}
	public Integer getIsStepOnThunder() {
		return isStepOnThunder;
	}
	public void setIsStepOnThunder(Integer isStepOnThunder) {
		this.isStepOnThunder = isStepOnThunder;
	}
	public BigDecimal getOddsAmount() {
		return oddsAmount;
	}
	public void setOddsAmount(BigDecimal oddsAmount) {
		this.oddsAmount = oddsAmount;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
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
