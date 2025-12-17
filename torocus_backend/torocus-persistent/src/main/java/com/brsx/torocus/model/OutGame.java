package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 外部游戏表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
@ApiModel(value = "OutGame", description="外部游戏表")
public class OutGame implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 编码
	 */
	@ApiModelProperty(value="编码", name="sn")
	private String sn;
	/**
	 * 名称
	 */
	@ApiModelProperty(value="名称", name="name")
	private String name;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态", name="status")
	private Integer status;
	/**
	 * 密匙
	 */
	@ApiModelProperty(value="密匙", name="")
	private String sk;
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


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getSn() {
		return sn;
	}
	public void setSn(String sn) {
		this.sn = sn;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public String getSk() {
		return sk;
	}
	public void setSk(String sk) {
		this.sk = sk;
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

}
