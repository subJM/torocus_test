package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 外部游戏原始账单
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
@ApiModel(value = "OutGameOglBill", description="外部游戏原始账单")
public class OutGameOglBill implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 赛事id
	 */
	@ApiModelProperty(value="赛事id", name="matchid")
	private String matchid;
	/**
	 * 赛事名称
	 */
	@ApiModelProperty(value="赛事名称", name="matchname")
	private String matchname;
	/**
	 * 游戏id
	 */
	@ApiModelProperty(value="游戏id", name="gameId")
	private Long gameId;
	/**
	 * 游戏编码
	 */
	@ApiModelProperty(value="游戏编码", name="gameSn")
	private String gameSn;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="userId")
	private Long userId;
	/**
	 * 消耗(积分或者币)
	 */
	@ApiModelProperty(value="消耗(积分或者币)", name="consume")
	private BigDecimal consume;
	/**
	 * 赢的金额
	 */
	@ApiModelProperty(value="赢的金额", name="win")
	private BigDecimal win;
	/**
	 * 比赛状态 
	 */
	@ApiModelProperty(value="比赛状态 ", name="mstatus")
	private Integer mstatus;
	/**
	 * 状态: 0待处理 1已处理
	 */
	@ApiModelProperty(value="状态: 0待处理 1已处理", name="state")
	private Integer state;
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
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="gmtCreate")
	private Date gmtCreate;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value="修改时间", name="gmtModified")
	private Date gmtModified;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getMatchid() {
		return matchid;
	}
	public void setMatchid(String matchid) {
		this.matchid = matchid;
	}
	public String getMatchname() {
		return matchname;
	}
	public void setMatchname(String matchname) {
		this.matchname = matchname;
	}
	public Long getGameId() {
		return gameId;
	}
	public void setGameId(Long gameId) {
		this.gameId = gameId;
	}
	public String getGameSn() {
		return gameSn;
	}
	public void setGameSn(String gameSn) {
		this.gameSn = gameSn;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public BigDecimal getConsume() {
		return consume;
	}
	public void setConsume(BigDecimal consume) {
		this.consume = consume;
	}
	public Integer getState() {
		return state;
	}
	public void setState(Integer state) {
		this.state = state;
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
	public Date getGmtCreate() {
		return gmtCreate;
	}
	public void setGmtCreate(Date gmtCreate) {
		this.gmtCreate = gmtCreate;
	}
	public Date getGmtModified() {
		return gmtModified;
	}
	public void setGmtModified(Date gmtModified) {
		this.gmtModified = gmtModified;
	}
	public BigDecimal getWin() {
		return win;
	}
	public void setWin(BigDecimal win) {
		this.win = win;
	}
	public Integer getMstatus() {
		return mstatus;
	}
	public void setMstatus(Integer mstatus) {
		this.mstatus = mstatus;
	}
	

}
