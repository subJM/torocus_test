package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "Group", description="群表")
public class Group implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 名称
	 */
	@ApiModelProperty(value="名称", name="name")
	private String name;
	/**
	 * 头像
	 */
	@ApiModelProperty(value="头像", name="img")
	private String img;
	/**
	 * 创建人
	 */
	@ApiModelProperty(value="创建人", name="creator")
	private Long creator;
	/**
	 * 群主
	 */
	@ApiModelProperty(value="群主", name="owner")
	private Long owner;
	/**
	 * 等级
	 */
	@ApiModelProperty(value="等级", name="levels")
	private String levels;
	/**
	 * 属性
	 */
	@ApiModelProperty(value="属性", name="attributes")
	private String attributes;
	/**
	 * 公告
	 */
	@ApiModelProperty(value="公告", name="notice")
	private String notice;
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
	 * 0禁用,1启用
	 */
	@ApiModelProperty(value="0禁用,1启用", name="status")
	private Integer status;
	/**
	 * 是否删除,0未删除,1已删除
	 */
	@ApiModelProperty(value="是否删除,0未删除,1已删除", name="isDel")
	private Integer isDel;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getImg() {
		return img;
	}
	public void setImg(String img) {
		this.img = img;
	}
	public Long getCreator() {
		return creator;
	}
	public void setCreator(Long creator) {
		this.creator = creator;
	}
	public Long getOwner() {
		return owner;
	}
	public void setOwner(Long owner) {
		this.owner = owner;
	}
	public String getLevels() {
		return levels;
	}
	public void setLevels(String levels) {
		this.levels = levels;
	}
	public String getAttributes() {
		return attributes;
	}
	public void setAttributes(String attributes) {
		this.attributes = attributes;
	}
	public String getNotice() {
		return notice;
	}
	public void setNotice(String notice) {
		this.notice = notice;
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
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public Integer getIsDel() {
		return isDel;
	}
	public void setIsDel(Integer isDel) {
		this.isDel = isDel;
	}

}
