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
@ApiModel(value = "UserWallet", description="用户钱包表")
public class UserWallet implements Serializable {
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
	 * 余额
	 */
	@ApiModelProperty(value="余额", name="balance")
	private BigDecimal balance;
	/**
	 * 冻结金额
	 */
	@ApiModelProperty(value="冻结金额", name="frozenAmount")
	private BigDecimal frozenAmount;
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
	/**
	 * 版本号
	 */
	@ApiModelProperty(value="版本号", name="version")
	private Long version;
	
	@ApiModelProperty(value="", name="bitTorocusTrc20")
	private BigDecimal bitTorocusTrc20;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="bitEth")
	private BigDecimal bitEth;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="bitBtc")
	private BigDecimal bitBtc;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="bitTorocusTrc20Addr")
	private String bitTorocusTrc20Addr;

	private BigDecimal bitTorocusErc20;

	private String bitTorocusErc20Addr;


	/**
	 * 
	 */
	@ApiModelProperty(value="", name="bitEthAddr")
	private String bitEthAddr;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="bitBtcAddr")
	private String bitBtcAddr;
	
	private BigDecimal bitUsdtErc20;
	
	private String bitUsdtErc20Addr;
	
    private BigDecimal bitXrp;
	
	private String bitXrpAddr;

	// TRX
	@ApiModelProperty(value="TRX 잔액", name="bitTrx")
	private BigDecimal bitTrx;
	
	@ApiModelProperty(value="TRX 지갑 주소", name="bitTrxAddr")
	private String bitTrxAddr;

	// BNB
	@ApiModelProperty(value="BNB 잔액", name="bitBnb")
	private BigDecimal bitBnb;
	
	@ApiModelProperty(value="BNB 지갑 주소", name="bitBnbAddr")
	private String bitBnbAddr;

	// SOL
	@ApiModelProperty(value="SOL 잔액", name="bitSol")
	private BigDecimal bitSol;
	
	@ApiModelProperty(value="SOL 지갑 주소", name="bitSolAddr")
	private String bitSolAddr;

	// CNM (BSC BEP-20)
	@ApiModelProperty(value="CNM 잔액", name="bitCnm")
	private BigDecimal bitCnm;
	
	@ApiModelProperty(value="CNM 지갑 주소", name="bitCnmAddr")
	private String bitCnmAddr;


	//torocus

	/**
	 * 游戏钱包
	 * @return
	 */
	private BigDecimal gameBalance;


	/**
	 * 返利钱包
	 * @return
	 */
	private BigDecimal rebateBalance;

	public BigDecimal getBitTorocusErc20() {
		return bitTorocusErc20;
	}

	public void setBitTorocusErc20(BigDecimal bitTorocusErc20) {
		this.bitTorocusErc20 = bitTorocusErc20;
	}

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
	public BigDecimal getBalance() {
		return balance;
	}
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	public BigDecimal getFrozenAmount() {
		return frozenAmount;
	}
	public void setFrozenAmount(BigDecimal frozenAmount) {
		this.frozenAmount = frozenAmount;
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
	public Long getVersion() {
		return version;
	}
	public void setVersion(Long version) {
		this.version = version;
	}
	public BigDecimal getBitTorocusTrc20() {
		return bitTorocusTrc20;
	}
	public void setBitTorocusTrc20(BigDecimal bitTorocusTrc20) {
		this.bitTorocusTrc20 = bitTorocusTrc20;
	}
	public BigDecimal getBitEth() {
		return bitEth;
	}
	public void setBitEth(BigDecimal bitEth) {
		this.bitEth = bitEth;
	}
	public BigDecimal getBitBtc() {
		return bitBtc;
	}
	public void setBitBtc(BigDecimal bitBtc) {
		this.bitBtc = bitBtc;
	}
	public String getBitEthAddr() {
		return bitEthAddr;
	}
	public void setBitEthAddr(String bitEthAddr) {
		this.bitEthAddr = bitEthAddr;
	}
	public String getBitBtcAddr() {
		return bitBtcAddr;
	}
	public void setBitBtcAddr(String bitBtcAddr) {
		this.bitBtcAddr = bitBtcAddr;
	}
	public BigDecimal getBitUsdtErc20() {
		return bitUsdtErc20;
	}
	public void setBitUsdtErc20(BigDecimal bitUsdtErc20) {
		this.bitUsdtErc20 = bitUsdtErc20;
	}
	public String getBitUsdtErc20Addr() {
		return bitUsdtErc20Addr;
	}
	public void setBitUsdtErc20Addr(String bitUsdtErc20Addr) {
		this.bitUsdtErc20Addr = bitUsdtErc20Addr;
	}
	public BigDecimal getBitXrp() {
		return bitXrp;
	}
	public void setBitXrp(BigDecimal bitXrp) {
		this.bitXrp = bitXrp;
	}
	public String getBitXrpAddr() {
		return bitXrpAddr;
	}
	public void setBitXrpAddr(String bitXrpAddr) {
		this.bitXrpAddr = bitXrpAddr;
	}

	public BigDecimal getGameBalance() {
		return gameBalance;
	}

	public void setGameBalance(BigDecimal gameBalance) {
		this.gameBalance = gameBalance;
	}

	public BigDecimal getRebateBalance() {
		return rebateBalance;
	}

	public void setRebateBalance(BigDecimal rebateBalance) {
		this.rebateBalance = rebateBalance;
	}

	public String getBitTorocusTrc20Addr() {
		return bitTorocusTrc20Addr;
	}

	public void setBitTorocusTrc20Addr(String bitTorocusTrc20Addr) {
		this.bitTorocusTrc20Addr = bitTorocusTrc20Addr;
	}



	public void setBitTorocusErc20Addr(String bitTorocusErc20Addr) {
		this.bitTorocusErc20Addr = bitTorocusErc20Addr;
	}

	public String getBitTorocusErc20Addr() {
		return bitTorocusErc20Addr;
	}
}
