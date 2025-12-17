package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户推送记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-11-03 10:04:06
 */
@ApiModel(value = "UserPushLog", description="用户推送记录表")
public class UserPushLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value="用户ID", name="uid")
	private Long uid;
	/**
	 * 内容
	 */
	@ApiModelProperty(value="内容", name="content")
	private String content;
	/**
	 * 状态:1 默认
	 */
	@ApiModelProperty(value="状态:1 默认", name="status")
	private Integer status;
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
	/**
	 * 创建时间格式化字段（yyyy-mm）
	 */
	@ApiModelProperty(value="创建时间格式化字段（yyyy-mm）", name="gmtCreateYm")
	private String gmtCreateYm;
	/**
	 * 创建时间格式化字段（yyyy-mm-dd）
	 */
	@ApiModelProperty(value="创建时间格式化字段（yyyy-mm-dd）", name="gmtCreateYmd")
	private String gmtCreateYmd;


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
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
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
	public String getGmtCreateYm() {
		return gmtCreateYm;
	}
	public void setGmtCreateYm(String gmtCreateYm) {
		this.gmtCreateYm = gmtCreateYm;
	}
	public String getGmtCreateYmd() {
		return gmtCreateYmd;
	}
	public void setGmtCreateYmd(String gmtCreateYmd) {
		this.gmtCreateYmd = gmtCreateYmd;
	}

}
