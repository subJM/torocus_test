package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群消息删除记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 */
@ApiModel(value = "GroupMsgDelLog", description="群消息删除记录表")
public class GroupMsgDelLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 甲方id
	 */
	@ApiModelProperty(value="甲方id", name="userId")
	private Long userId;
	/**
	 * 群id
	 */
	@ApiModelProperty(value="群id", name="groupId")
	private Long groupId;
	/**
	 * 删除时间节点
	 */
	@ApiModelProperty(value="删除时间节点", name="delTimeNode")
	private Date delTimeNode;


	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public Long getGroupId() {
		return groupId;
	}
	public void setGroupId(Long groupId) {
		this.groupId = groupId;
	}
	public Date getDelTimeNode() {
		return delTimeNode;
	}
	public void setDelTimeNode(Date delTimeNode) {
		this.delTimeNode = delTimeNode;
	}

}
