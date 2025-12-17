package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群消息记录
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "GroupMsg", description="群消息记录")
public class GroupMsg implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 类型:text文本  image 图片   file 文件  sendredpackets  发送红包 rcredpackets领取红包 card 名片  tip @消息  notice 通知  reward 奖励
	 */
	@ApiModelProperty(value="类型:text文本  image 图片   file 文件  sendredpackets  发送红包 rcredpackets领取红包 card 名片  tip @消息  notice 通知  reward 奖励", name="type")
	private String type;
	/**
	 * 群id
	 */
	@ApiModelProperty(value="群id", name="groupId")
	private Long groupId;
	/**
	 * 发送人id
	 */
	@ApiModelProperty(value="发送人id", name="uid")
	private Long uid;
	/**
	 * 内容
	 */
	@ApiModelProperty(value="内容", name="content")
	private String content;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="created")
	private Date created;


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
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}

}
