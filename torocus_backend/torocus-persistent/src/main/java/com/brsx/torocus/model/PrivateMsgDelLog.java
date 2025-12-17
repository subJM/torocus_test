package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 个人消息删除记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 */
@ApiModel(value = "PrivateMsgDelLog", description="个人消息删除记录表")
public class PrivateMsgDelLog implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@ApiModelProperty(value="", name="id")
	private Long id;
	/**
	 * 甲方id
	 */
	@ApiModelProperty(value="甲方id", name="firstPartyId")
	private Long firstPartyId;
	/**
	 * 乙方id
	 */
	@ApiModelProperty(value="乙方id", name="secondPartyId")
	private Long secondPartyId;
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
	public Long getFirstPartyId() {
		return firstPartyId;
	}
	public void setFirstPartyId(Long firstPartyId) {
		this.firstPartyId = firstPartyId;
	}
	public Long getSecondPartyId() {
		return secondPartyId;
	}
	public void setSecondPartyId(Long secondPartyId) {
		this.secondPartyId = secondPartyId;
	}
	public Date getDelTimeNode() {
		return delTimeNode;
	}
	public void setDelTimeNode(Date delTimeNode) {
		this.delTimeNode = delTimeNode;
	}

}
