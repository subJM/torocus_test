package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 游戏押金配置
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
@ApiModel(value = "UserGameDepositCfg", description="游戏押金配置")
public class UserGameDepositCfg implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 押金
	 */
	@ApiModelProperty(value="押金", name="deposit")
	private BigDecimal deposit;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public BigDecimal getDeposit() {
		return deposit;
	}
	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

}
