package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
@ApiModel(value = "OutToken", description="")
public class OutToken implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * token值
	 */
	@ApiModelProperty(value="token值", name="token")
	private String token;
	/**
	 * 失效时间
	 */
	@ApiModelProperty(value="失效时间", name="expireTime")
	private Date expireTime;
	/**
	 * token对应的信息
	 */
	@ApiModelProperty(value="token对应的信息", name="infos")
	private String infos;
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
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public Date getExpireTime() {
		return expireTime;
	}
	public void setExpireTime(Date expireTime) {
		this.expireTime = expireTime;
	}
	public String getInfos() {
		return infos;
	}
	public void setInfos(String infos) {
		this.infos = infos;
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
