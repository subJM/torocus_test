package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户投诉表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "UserComplaint", description="用户投诉表")
public class UserComplaint implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 类型:0 投诉用户 1 投诉群 2投诉群成员
	 */
	@ApiModelProperty(value="类型:0 投诉用户 1 投诉群 2投诉群成员", name="type")
	private Integer type;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="uid")
	private Long uid;
	/**
	 * 被投诉群id
	 */
	@ApiModelProperty(value="被投诉群id", name="targetGroupId")
	private Long targetGroupId;
	/**
	 * 被投诉的用户id
	 */
	@ApiModelProperty(value="被投诉的用户id", name="targetUid")
	private Long targetUid;
	/**
	 * 原因
	 */
	@ApiModelProperty(value="原因", name="reason")
	private String reason;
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
	/**
	 * 0未解决  1已解决
	 */
	@ApiModelProperty(value="0未解决  1已解决", name="isSolve")
	private Integer isSolve;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Integer getType() {
		return type;
	}
	public void setType(Integer type) {
		this.type = type;
	}
	public Long getUid() {
		return uid;
	}
	public void setUid(Long uid) {
		this.uid = uid;
	}
	public Long getTargetGroupId() {
		return targetGroupId;
	}
	public void setTargetGroupId(Long targetGroupId) {
		this.targetGroupId = targetGroupId;
	}
	public Long getTargetUid() {
		return targetUid;
	}
	public void setTargetUid(Long targetUid) {
		this.targetUid = targetUid;
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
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
	public Integer getIsSolve() {
		return isSolve;
	}
	public void setIsSolve(Integer isSolve) {
		this.isSolve = isSolve;
	}

}
