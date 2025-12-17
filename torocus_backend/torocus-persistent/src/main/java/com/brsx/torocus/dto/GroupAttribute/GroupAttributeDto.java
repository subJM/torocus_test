package com.brsx.torocus.dto.GroupAttribute;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;
import java.util.Map;

@ApiModel(value = "GroupAttributeDto", description="群属性")
public class GroupAttributeDto {

	@ApiModelProperty(value="群认证 默认开启", name="jionAuth")
	private Boolean jionAuth;

	@ApiModelProperty(value="群成员保护 默认关闭", name="memberProtect")
	private Boolean memberProtect;

	@ApiModelProperty(value="是否允许聊天 默认开启", name="allowSpeak")
	private Boolean allowSpeak;

	@ApiModelProperty(value="是否使用密码  默认关闭", name="usePwd")
	private Boolean usePwd;

	@ApiModelProperty(value="是否允许抢雷红包  默认开启", name="allowRedPacketsRob")
	private Boolean allowRedPacketsRob;

	@ApiModelProperty(value="雷红包金额上下限额度", name="thunderPacketsAmountLimit")
	private ThunderPacketsAmountLimit thunderPacketsAmountLimit;

	@ApiModelProperty(value="普通/手气红包金额上下限额度", name="commonPacketsAmountLimit")
	private ThunderPacketsAmountLimit commonPacketsAmountLimit;

	@ApiModelProperty(value="雷红包个数对应赔付倍数", name="oddsList")
	private List<OddsList> oddsList;

	@ApiModelProperty(value="是否允许发雷红包  默认开启", name="allowThunder")
	private Boolean allowThunder;

	@ApiModelProperty(value="群ID", name="groupId")
	private Long groupId;

	@ApiModelProperty(value="群成员上限", name="maxMemberCount")
	private Integer maxMemberCount;

	public Boolean getJionAuth() {
		return jionAuth;
	}

	public void setJionAuth(Boolean jionAuth) {
		this.jionAuth = jionAuth;
	}

	public Boolean getMemberProtect() {
		return memberProtect;
	}

	public void setMemberProtect(Boolean memberProtect) {
		this.memberProtect = memberProtect;
	}

	public Boolean getAllowSpeak() {
		return allowSpeak;
	}

	public void setAllowSpeak(Boolean allowSpeak) {
		this.allowSpeak = allowSpeak;
	}

	public Boolean getUsePwd() {
		return usePwd;
	}

	public void setUsePwd(Boolean usePwd) {
		this.usePwd = usePwd;
	}

	public Boolean getAllowRedPacketsRob() {
		return allowRedPacketsRob;
	}

	public void setAllowRedPacketsRob(Boolean allowRedPacketsRob) {
		this.allowRedPacketsRob = allowRedPacketsRob;
	}
	
	public Boolean getAllowThunder() {
		return allowThunder;
	}

	public void setAllowThunder(Boolean allowThunder) {
		this.allowThunder = allowThunder;
	}

	public Long getGroupId() {
		return groupId;
	}

	public void setGroupId(Long groupId) {
		this.groupId = groupId;
	}

	public ThunderPacketsAmountLimit getThunderPacketsAmountLimit() {
		return thunderPacketsAmountLimit;
	}

	public void setThunderPacketsAmountLimit(ThunderPacketsAmountLimit thunderPacketsAmountLimit) {
		this.thunderPacketsAmountLimit = thunderPacketsAmountLimit;
	}

	public List<OddsList> getOddsList() {
		return oddsList;
	}

	public void setOddsList(List<OddsList> oddsList) {
		this.oddsList = oddsList;
	}

	public ThunderPacketsAmountLimit getCommonPacketsAmountLimit() {
		return commonPacketsAmountLimit;
	}

	public void setCommonPacketsAmountLimit(ThunderPacketsAmountLimit commonPacketsAmountLimit) {
		this.commonPacketsAmountLimit = commonPacketsAmountLimit;
	}

	public Integer getMaxMemberCount() {
		return maxMemberCount;
	}

	public void setMaxMemberCount(Integer maxMemberCount) {
		this.maxMemberCount = maxMemberCount;
	}
}
