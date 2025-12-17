package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群消息未推送成功记录
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "GroupUnpushMsg", description="群消息未推送成功记录")
public class GroupUnpushMsg implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 群消息记录id
	 */
	@ApiModelProperty(value="群消息记录id", name="msgId")
	private Long msgId;
	/**
	 * 类型:text文本  image 图片   file 文件  sendredpackets  发送红包 rcredpackets领取红包 card 名片  tip @消息  reward 奖励
	 */
	@ApiModelProperty(value="类型:text文本  image 图片   file 文件  sendredpackets  发送红包 rcredpackets领取红包 card 名片  tip @消息  reward 奖励", name="type")
	private String type;
	/**
	 * 群id
	 */
	@ApiModelProperty(value="群id", name="groupId")
	private Long groupId;
	/**
	 * 发送人
	 */
	@ApiModelProperty(value="发送人", name="uid")
	private Long uid;
	/**
	 * 接收人id
	 */
	@ApiModelProperty(value="接收人id", name="ruid")
	private Long ruid;
	/**
	 * 内容
	 */
	@ApiModelProperty(value="内容", name="content")
	private String content;
	/**
	 * 0推送成功  1推送失败
	 */
	@ApiModelProperty(value="0推送成功  1推送失败", name="isPush")
	private Integer isPush;
	/**
	 * 创建成功
	 */
	@ApiModelProperty(value="创建成功", name="created")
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
	public Long getMsgId() {
		return msgId;
	}
	public void setMsgId(Long msgId) {
		this.msgId = msgId;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public Long getGroupId() {
		return groupId;
	}
	public void setGroupId(Long groupId) {
		this.groupId = groupId;
	}
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public Long getRuid() {
		return ruid;
	}
	public void setRuid(Long ruid) {
		this.ruid = ruid;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public Integer getIsPush() {
		return isPush;
	}
	public void setIsPush(Integer isPush) {
		this.isPush = isPush;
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
