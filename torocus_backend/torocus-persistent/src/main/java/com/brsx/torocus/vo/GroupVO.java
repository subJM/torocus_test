package com.brsx.torocus.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

@ApiModel(value = "GroupVO", description="群数据")
public class GroupVO {

	@ApiModelProperty(value="群名称", name="groupName")
	private String groupName;
	@ApiModelProperty(value="用户id,数字类型的数组", name="memberIds")
	private List<Long> memberIds;

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public List<Long> getMemberIds() {
		return memberIds;
	}

	public void setMemberIds(List<Long> memberIds) {
		this.memberIds = memberIds;
	}
}
