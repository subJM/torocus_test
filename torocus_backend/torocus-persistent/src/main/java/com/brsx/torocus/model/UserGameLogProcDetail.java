package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户游戏记录的过程详情
 * 
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:41
 */
@ApiModel(value = "UserGameLogProcDetail", description="用户游戏记录的过程详情")
public class UserGameLogProcDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 游戏日志id
	 */
	@ApiModelProperty(value="游戏日志id", name="userGameLogId")
	private Long userGameLogId;
	/**
	 * 发起方分数
	 */
	@ApiModelProperty(value="发起方分数", name="startUidScore")
	private Integer startUidScore;
	/**
	 * 接受方分数
	 */
	@ApiModelProperty(value="接受方分数", name="recUidScore")
	private Integer recUidScore;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value="开始时间", name="created")
	private Date created;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getUserGameLogId() {
		return userGameLogId;
	}
	public void setUserGameLogId(Long userGameLogId) {
		this.userGameLogId = userGameLogId;
	}
	public Integer getStartUidScore() {
		return startUidScore;
	}
	public void setStartUidScore(Integer startUidScore) {
		this.startUidScore = startUidScore;
	}
	public Integer getRecUidScore() {
		return recUidScore;
	}
	public void setRecUidScore(Integer recUidScore) {
		this.recUidScore = recUidScore;
	}
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}

}
