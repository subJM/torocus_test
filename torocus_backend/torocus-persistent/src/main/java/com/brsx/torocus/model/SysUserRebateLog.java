package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 代理分成流水
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
@ApiModel(value = "SysUserRebateLog", description="代理分成流水")
public class SysUserRebateLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 类型:pf 平台 d1  一级代理  d2 二级代理  
	 */
	@ApiModelProperty(value="类型:pf 平台 d1  一级代理  d2 二级代理  ", name="type")
	private String type;
	/**
	 * 游戏编码
	 */
	@ApiModelProperty(value="游戏编码", name="gameSn")
	private String gameSn;
	/**
	 * 游戏id
	 */
	@ApiModelProperty(value="游戏id", name="gameId")
	private Long gameId;
	/**
	 * 游戏名称
	 */
	@ApiModelProperty(value="游戏名称", name="gameName")
	private String gameName;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="sUserId")
	private Long sUserId;
	/**
	 * 玩家id
	 */
	@ApiModelProperty(value="玩家id", name="cUserId")
	private Long cUserId;
	/**
	 * 玩家手机号
	 */
	@ApiModelProperty(value="玩家手机号", name="cUserPhone")
	private String cUserPhone;
	/**
	 * 计算基数金额
	 */
	@ApiModelProperty(value="计算基数金额", name="baseAmount")
	private BigDecimal baseAmount;
	/**
	 * 提成比例
	 */
	@ApiModelProperty(value="提成比例", name="rebateRate")
	private BigDecimal rebateRate;
	/**
	 * 返利金额
	 */
	@ApiModelProperty(value="返利金额", name="rcAmount")
	private BigDecimal rcAmount;
	/**
	 * 备注
	 */
	@ApiModelProperty(value="备注", name="remarks")
	private String remarks;
	/**
	 * 状态:0待入账  1已入账
	 */
	@ApiModelProperty(value="状态:0待入账  1已入账", name="status")
	private Integer status;
	/**
	 * 提现状态:0待提现  1已提现
	 */
	@ApiModelProperty(value="提现状态:0待提现  1已提现", name="txstatus")
	private Integer txstatus;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="gmtCreate")
	private Date gmtCreate;
	/**
	 * 创建时间格式化yyyy-mm
	 */
	@ApiModelProperty(value="创建时间格式化yyyy-mm", name="gmtCreateYdstr")
	private String gmtCreateYdstr;
	/**
	 * 创建时间格式化yyyy-mm-dd
	 */
	@ApiModelProperty(value="创建时间格式化yyyy-mm-dd", name="gmtCreateYdmstr")
	private String gmtCreateYdmstr;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value="修改时间", name="gmtModified")
	private Date gmtModified;
	
	private Long rcId;
	
	private Long billId;
	
	/**
	 * 游戏来源: in 内部  out 外部
	 */
	@ApiModelProperty(value="游戏来源: in 内部  out 外部", name="gameFrom")
	private String gameFrom;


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
	public String getGameSn() {
		return gameSn;
	}
	public void setGameSn(String gameSn) {
		this.gameSn = gameSn;
	}
	public Long getGameId() {
		return gameId;
	}
	public void setGameId(Long gameId) {
		this.gameId = gameId;
	}
	public String getGameName() {
		return gameName;
	}
	public void setGameName(String gameName) {
		this.gameName = gameName;
	}
	public Long getSUserId() {
		return sUserId;
	}
	public void setSUserId(Long sUserId) {
		this.sUserId = sUserId;
	}
	public Long getCUserId() {
		return cUserId;
	}
	public void setCUserId(Long cUserId) {
		this.cUserId = cUserId;
	}
	public String getCUserPhone() {
		return cUserPhone;
	}
	public void setCUserPhone(String cUserPhone) {
		this.cUserPhone = cUserPhone;
	}
	public BigDecimal getBaseAmount() {
		return baseAmount;
	}
	public void setBaseAmount(BigDecimal baseAmount) {
		this.baseAmount = baseAmount;
	}
	public BigDecimal getRebateRate() {
		return rebateRate;
	}
	public void setRebateRate(BigDecimal rebateRate) {
		this.rebateRate = rebateRate;
	}
	public BigDecimal getRcAmount() {
		return rcAmount;
	}
	public void setRcAmount(BigDecimal rcAmount) {
		this.rcAmount = rcAmount;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public Integer getTxstatus() {
		return txstatus;
	}
	public void setTxstatus(Integer txstatus) {
		this.txstatus = txstatus;
	}
	public Date getGmtCreate() {
		return gmtCreate;
	}
	public void setGmtCreate(Date gmtCreate) {
		this.gmtCreate = gmtCreate;
	}
	public String getGmtCreateYdstr() {
		return gmtCreateYdstr;
	}
	public void setGmtCreateYdstr(String gmtCreateYdstr) {
		this.gmtCreateYdstr = gmtCreateYdstr;
	}
	public String getGmtCreateYdmstr() {
		return gmtCreateYdmstr;
	}
	public void setGmtCreateYdmstr(String gmtCreateYdmstr) {
		this.gmtCreateYdmstr = gmtCreateYdmstr;
	}
	public Date getGmtModified() {
		return gmtModified;
	}
	public void setGmtModified(Date gmtModified) {
		this.gmtModified = gmtModified;
	}
	public Long getsUserId() {
		return sUserId;
	}
	public void setsUserId(Long sUserId) {
		this.sUserId = sUserId;
	}
	public Long getcUserId() {
		return cUserId;
	}
	public void setcUserId(Long cUserId) {
		this.cUserId = cUserId;
	}
	public String getcUserPhone() {
		return cUserPhone;
	}
	public void setcUserPhone(String cUserPhone) {
		this.cUserPhone = cUserPhone;
	}
	public Long getRcId() {
		return rcId;
	}
	public void setRcId(Long rcId) {
		this.rcId = rcId;
	}
	public Long getBillId() {
		return billId;
	}
	public void setBillId(Long billId) {
		this.billId = billId;
	}
	public String getGameFrom() {
		return gameFrom;
	}
	public void setGameFrom(String gameFrom) {
		this.gameFrom = gameFrom;
	}
	
	
	

}
