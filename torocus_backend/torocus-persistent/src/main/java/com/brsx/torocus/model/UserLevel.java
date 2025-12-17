package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户层级关系
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "UserLevel", description="用户层级关系")
public class UserLevel implements Serializable {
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
	 * 邀请人id
	 */
	@ApiModelProperty(value="邀请人id", name="inviterUid")
	private Long inviterUid;
	/**
	 * 代理标识:0否 1是
	 */
	@ApiModelProperty(value="代理标识:0否 1是", name="isAgent")
	private Integer isAgent;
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
	public Long getInviterUid() {
		return inviterUid;
	}
	public void setInviterUid(Long inviterUid) {
		this.inviterUid = inviterUid;
	}
	public Integer getIsAgent() {
		return isAgent;
	}
	public void setIsAgent(Integer isAgent) {
		this.isAgent = isAgent;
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
