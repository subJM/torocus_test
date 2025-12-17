package com.brsx.torocus.model;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户钱包表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Data
@ApiModel(value = "UserOrderSg", description="用户三国订单表")
public class UserOrderSg implements Serializable {
	private static final long serialVersionUID = 1L;


	@ApiModelProperty(value="", name="id")
	private Long id;

	@ApiModelProperty(value="订单ID", name="orderId")
	private Long orderId;

	@ApiModelProperty(value="bit类型", name="bitType")
	private String bitType;

	@ApiModelProperty(value="用户ID", name="userId")
	private Long userId;

	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;

	@ApiModelProperty(value="游戏sn", name="gsn")
	private String gsn;

	@ApiModelProperty(value="状态", name="status")
	private Integer status;

	@ApiModelProperty(value="check字符串", name="ckStr")
	private String ckStr;

	@ApiModelProperty(value="创建时间", name="createtime")
	private Date createtime;

}
