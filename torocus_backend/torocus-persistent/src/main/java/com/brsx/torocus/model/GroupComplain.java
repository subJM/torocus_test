package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群投诉
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-31 14:03:30
 */
@ApiModel(value = "GroupComplain", description="群投诉")
public class GroupComplain implements Serializable {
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
	@ApiModelProperty(value="内容", name="content")
	private String content;
	/**
	 * 投诉人
	 */
	@ApiModelProperty(value="投诉人", name="createBy")
	private Long createBy;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value="开始时间", name="createTime")
	private Date createTime;
	/**
	 * 更新人
	 */
	@ApiModelProperty(value="更新人", name="updateBy")
	private Long updateBy;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间", name="updateTime")
	private Date updateTime;
	/**
	 * 备用
	 */
	@ApiModelProperty(value="备用", name="status")
	private Integer status;
	/**
	 * 图片地址
	 */
	@ApiModelProperty(value="图片地址", name="imageUrl")
	private String imageUrl;
	/**
	 * 投诉群ID
	 */
	@ApiModelProperty(value="投诉群ID", name="groupId")
	private Long groupId;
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
	public Long getCreateBy() {
		return createBy;
	}
	public void setCreateBy(Long createBy) {
		this.createBy = createBy;
	}
	public Date getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	public Long getUpdateBy() {
		return updateBy;
	}
	public void setUpdateBy(Long updateBy) {
		this.updateBy = updateBy;
	}
	public Date getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public Long getGroupId() {
		return groupId;
	}
	public void setGroupId(Long groupId) {
		this.groupId = groupId;
	}
	public Integer getIsDelete() {
		return isDelete;
	}
	public void setIsDelete(Integer isDelete) {
		this.isDelete = isDelete;
	}

}
