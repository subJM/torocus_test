package com.brsx.torocus.model;


import java.math.BigDecimal;
import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群红包
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "RedPacketsGroup", description="群红包")
public class RedPacketsGroup implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 聊天记录id
	 */
	@ApiModelProperty(value="聊天记录id", name="chatGroupLogId")
	private Long chatGroupLogId;
	/**
	 * 类型:luck 手气红包   thunder  雷红包
	 */
	@ApiModelProperty(value="类型:luck 手气红包   thunder  雷红包", name="type")
	private String type;
	/**
	 * 发送人
	 */
	@ApiModelProperty(value="发送人", name="uid")
	private Long uid;
	/**
	 * 金额
	 */
	@ApiModelProperty(value="金额", name="amount")
	private BigDecimal amount;
	/**
	 * 个数
	 */
	@ApiModelProperty(value="个数", name="num")
	private Integer num;
	/**
	 * 留言
	 */
	@ApiModelProperty(value="留言", name="message")
	private String message;
	/**
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间", name="expireTime")
	private Date expireTime;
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
	/**
	 * 状态:wait 待领取 allreceive 全部领取  partreceive 部分领取  expire 过期  
	 */
	@ApiModelProperty(value="状态:wait 待领取 allreceive 全部领取  partreceive 部分领取  expire 过期  ", name="status")
	private String status;
	/**
	 * 雷值:数据字符串["1","2"]
	 */
	@ApiModelProperty(value="雷值:数据字符串[1,2]", name="thunderValues")
	private String thunderValues;
	/**
	 * 赔率
	 */
	@ApiModelProperty(value="赔率", name="odds")
	private BigDecimal odds;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getChatGroupLogId() {
		return chatGroupLogId;
	}
	public void setChatGroupLogId(Long chatGroupLogId) {
		this.chatGroupLogId = chatGroupLogId;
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
	public Integer getNum() {
		return num;
	}
	public void setNum(Integer num) {
		this.num = num;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public Date getExpireTime() {
		return expireTime;
	}
	public void setExpireTime(Date expireTime) {
		this.expireTime = expireTime;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getThunderValues() {
		return thunderValues;
	}
	public void setThunderValues(String thunderValues) {
		this.thunderValues = thunderValues;
	}
	public BigDecimal getOdds() {
		return odds;
	}
	public void setOdds(BigDecimal odds) {
		this.odds = odds;
	}

}
