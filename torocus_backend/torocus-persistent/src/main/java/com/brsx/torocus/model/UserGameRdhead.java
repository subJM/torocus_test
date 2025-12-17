package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户游戏随机头像表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-27 12:02:04
 */
@ApiModel(value = "UserGameRdhead", description="用户游戏随机头像表")
public class UserGameRdhead implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 地址
	 */
	@ApiModelProperty(value="地址", name="path")
	private String path;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}

}
