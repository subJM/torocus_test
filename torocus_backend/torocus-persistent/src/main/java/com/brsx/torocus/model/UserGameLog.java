package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户游戏记录
 * 
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:40
 */
@ApiModel(value = "UserGameLog", description="用户游戏记录")
public class UserGameLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 消息id
	 */
	@ApiModelProperty(value="消息id", name="msgId")
	private Long msgId;
	/**
	 * 发起人id
	 */
	@ApiModelProperty(value="发起人id", name="startUid")
	private Long startUid;
	/**
	 * 接受方id
	 */
	@ApiModelProperty(value="接受方id", name="recUid")
	private Long recUid;
	
	/**
	 * 类型:invite  邀请  rdmatch 随机匹配
	 */
	@ApiModelProperty(value="类型:invite  邀请  rdmatch 随机匹配", name="type")
	private String type;
	/**
	 * 押金
	 */
	@ApiModelProperty(value="押金", name="depositAmount")
	private BigDecimal depositAmount;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value="开始时间", name="startTime")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value="结束时间", name="endTime")
	private Date endTime;
	/**
	 * 标题
	 */
	@ApiModelProperty(value="标题", name="title")
	private String title;
	/**
	 * 发起方分数
	 */
	@ApiModelProperty(value="发起方分数", name="startUidScore")
	private Integer startUidScore;
	/**
	 * 接受方分数
	 */
	@ApiModelProperty(value="接受方分数", name="recUidScore")
	private Integer recUidScore;
	/**
	 * 赢家id
	 */
	@ApiModelProperty(value="赢家id", name="winUid")
	private Long winUid;
	/**
	 * 输家id
	 */
	@ApiModelProperty(value="输家id", name="lossUid")
	private Long lossUid;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态", name="status")
	private Integer status;
	/**
	 * 游戏名称
	 */
	@ApiModelProperty(value="游戏名称", name="gameName")
	private String gameName;
	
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
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间", name="expTime")
	private Date expTime;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public Long getMsgId() {
		return msgId;
	}

	public void setMsgId(Long msgId) {
		this.msgId = msgId;
	}

	public Long getStartUid() {
		return startUid;
	}
	public void setStartUid(Long startUid) {
		this.startUid = startUid;
	}
	public Long getRecUid() {
		return recUid;
	}
	public void setRecUid(Long recUid) {
		this.recUid = recUid;
	}
	public BigDecimal getDepositAmount() {
		return depositAmount;
	}
	public void setDepositAmount(BigDecimal depositAmount) {
		this.depositAmount = depositAmount;
	}
	public Date getStartTime() {
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}
	public Date getEndTime() {
		return endTime;
	}
	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public Integer getStartUidScore() {
		return startUidScore;
	}
	public void setStartUidScore(Integer startUidScore) {
		this.startUidScore = startUidScore;
	}
	public Integer getRecUidScore() {
		return recUidScore;
	}
	public void setRecUidScore(Integer recUidScore) {
		this.recUidScore = recUidScore;
	}
	public Long getWinUid() {
		return winUid;
	}
	public void setWinUid(Long winUid) {
		this.winUid = winUid;
	}
	public Long getLossUid() {
		return lossUid;
	}
	public void setLossUid(Long lossUid) {
		this.lossUid = lossUid;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getGameName() {
		return gameName;
	}

	public void setGameName(String gameName) {
		this.gameName = gameName;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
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
	public Date getExpTime() {
		return expTime;
	}
	public void setExpTime(Date expTime) {
		this.expTime = expTime;
	}
	
	
	
	
}
