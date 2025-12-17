package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 系统公告
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "SysNotice", description="系统公告")
public class SysNotice implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value="标题", name="title")
	private String title;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="content")
	private String content;
	/**
	 * 备注
	 */
	@ApiModelProperty(value="备注", name="updated")
	private Date updated;
	/**
	 * 
	 */
	@ApiModelProperty(value="", name="created")
	private Date created;
	/**
	 * 0禁用 1 启用
	 */
	@ApiModelProperty(value="0禁用 1 启用", name="status")
	private Integer status;
	/**
	 * 0未删除,1已删除
	 */
	@ApiModelProperty(value="0未删除,1已删除", name="isDelete")
	private Integer isDelete;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public Date getUpdated() {
		return updated;
	}
	public void setUpdated(Date updated) {
		this.updated = updated;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public Integer getIsDelete() {
		return isDelete;
	}
	public void setIsDelete(Integer isDelete) {
		this.isDelete = isDelete;
	}

}
