package com.brsx.torocus.model;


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
public class UserWalletNts implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 *
	 */
	private Long id;
	/**
	 * 用户id
	 */
	private Long uid;


	private String bitTorocusTrc20Addr;
	private BigDecimal bitTorocusTrc20;
	private String bitEthAddr;
	private BigDecimal bitTorocusErc20;

}
