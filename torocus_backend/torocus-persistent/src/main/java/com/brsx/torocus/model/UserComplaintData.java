package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户投诉附件表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@ApiModel(value = "UserComplaintData", description="用户投诉附件表")
public class UserComplaintData implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 投诉id
	 */
	@ApiModelProperty(value="投诉id", name="userComplaintId")
	private Long userComplaintId;
	/**
	 * 类型:0 图片
	 */
	@ApiModelProperty(value="类型:0 图片", name="type")
	private Integer type;
	/**
	 * 地址
	 */
	@ApiModelProperty(value="地址", name="dataUrl")
	private String dataUrl;
	/**
	 * 排序
	 */
	@ApiModelProperty(value="排序", name="seq")
	private Integer seq;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getUserComplaintId() {
		return userComplaintId;
	}
	public void setUserComplaintId(Long userComplaintId) {
		this.userComplaintId = userComplaintId;
	}
	public Integer getType() {
		return type;
	}
	public void setType(Integer type) {
		this.type = type;
	}
	public String getDataUrl() {
		return dataUrl;
	}
	public void setDataUrl(String dataUrl) {
		this.dataUrl = dataUrl;
	}
	public Integer getSeq() {
		return seq;
	}
	public void setSeq(Integer seq) {
		this.seq = seq;
	}

}
