package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群成员
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "GroupMembers", description="群成员")
public class GroupMembers implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 群id
	 */
	@ApiModelProperty(value="群id", name="groupId")
	private Long groupId;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="uid")
	private Long uid;
	/**
	 * 备注
	 */
	@ApiModelProperty(value="备注", name="qName")
	private String qName;
	/**
	 * 消息静音:0否 1 是
	 */
	@ApiModelProperty(value="消息静音:0否 1 是", name="mute")
	private Integer mute;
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
	 * 是否管理员:0否 1 是
	 */
	@ApiModelProperty(value="是否管理员:0否 1 是", name="managerFlag")
	private Integer managerFlag;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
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
	public String getQName() {
		return qName;
	}
	public void setQName(String qName) {
		this.qName = qName;
	}
	public Integer getMute() {
		return mute;
	}
	public void setMute(Integer mute) {
		this.mute = mute;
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
	public Integer getManagerFlag() {
		return managerFlag;
	}
	public void setManagerFlag(Integer managerFlag) {
		this.managerFlag = managerFlag;
	}

}
