package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 外部服务调用日志
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
@ApiModel(value = "OutCallServerLog", description="外部服务调用日志")
public class OutCallServerLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键", name="id")
	private Long id;
	/**
	 * 游戏编码
	 */
	@ApiModelProperty(value="游戏编码", name="gameSn")
	private String gameSn;
	/**
	 * 游戏id
	 */
	@ApiModelProperty(value="游戏id", name="gameId")
	private Long gameId;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value="用户id", name="userId")
	private String userId;
	/**
	 * ip地址
	 */
	@ApiModelProperty(value="ip地址", name="reqIp")
	private String reqIp;
	/**
	 * 目标地址
	 */
	@ApiModelProperty(value="目标地址", name="targetUrl")
	private String targetUrl;
	/**
	 * 请求信息
	 */
	@ApiModelProperty(value="请求信息", name="reqParamInfo")
	private String reqParamInfo;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间", name="gmtCreate")
	private Date gmtCreate;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getGameSn() {
		return gameSn;
	}
	public void setGameSn(String gameSn) {
		this.gameSn = gameSn;
	}
	public Long getGameId() {
		return gameId;
	}
	public void setGameId(Long gameId) {
		this.gameId = gameId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public String getReqIp() {
		return reqIp;
	}
	public void setReqIp(String reqIp) {
		this.reqIp = reqIp;
	}
	public String getTargetUrl() {
		return targetUrl;
	}
	public void setTargetUrl(String targetUrl) {
		this.targetUrl = targetUrl;
	}
	public String getReqParamInfo() {
		return reqParamInfo;
	}
	public void setReqParamInfo(String reqParamInfo) {
		this.reqParamInfo = reqParamInfo;
	}
	public Date getGmtCreate() {
		return gmtCreate;
	}
	public void setGmtCreate(Date gmtCreate) {
		this.gmtCreate = gmtCreate;
	}

}
