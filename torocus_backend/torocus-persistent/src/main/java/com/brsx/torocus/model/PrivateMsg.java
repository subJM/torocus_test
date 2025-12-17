package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 个人消息记录
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "PrivateMsg", description="个人消息记录")
public class PrivateMsg implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 类型:text文本  image 图片   file 文件  sd_redpackets  发送红包 rcredpackets领取红包 card名片
	 */
	@ApiModelProperty(value="类型:text文本  image 图片   file 文件  sd_redpackets  发送红包 rcredpackets领取红包 card名片", name="type")
	private String type;
	/**
	 * 发送人
	 */
	@ApiModelProperty(value="发送人", name="uid")
	private Long uid;
	/**
	 * 接收人
	 */
	@ApiModelProperty(value="接收人", name="ruid")
	private Long ruid;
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
	 * 0推送成功  1推送失败
	 */
	@ApiModelProperty(value="0推送成功  1推送失败", name="isPush")
	private Integer isPush;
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
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public Integer getIsPush() {
		return isPush;
	}
	public void setIsPush(Integer isPush) {
		this.isPush = isPush;
	}
	public Date getModifyed() {
		return modifyed;
	}
	public void setModifyed(Date modifyed) {
		this.modifyed = modifyed;
	}

}
