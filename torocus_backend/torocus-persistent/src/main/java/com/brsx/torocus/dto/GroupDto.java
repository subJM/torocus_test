package com.brsx.torocus.dto;


import com.brsx.torocus.model.Group;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

public class GroupDto extends Group implements Serializable {

    private static final long serialVersionUID = 6325770796271251697L;

    private List<GroupMembersDto> members;

    private Integer isTop;

    private Integer isCloseSound;

    private int isDelete;

    private int isRemove;

    @ApiModelProperty(value="管理员人数", name="managerCount")
    private int managerCount;

    @ApiModelProperty(value="群申请数量", name="applyCount")
    private int applyCount;


    public List<GroupMembersDto> getMembers() {
        return members;
    }

    public void setMembers(List<GroupMembersDto> members) {
        this.members = members;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Integer getIsCloseSound() {
        return isCloseSound;
    }

    public void setIsCloseSound(Integer isCloseSound) {
        this.isCloseSound = isCloseSound;
    }

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }

    public int getIsRemove() {
        return isRemove;
    }

    public void setIsRemove(int isRemove) {
        this.isRemove = isRemove;
    }

    public int getManagerCount() {
        return managerCount;
    }

    public void setManagerCount(int managerCount) {
        this.managerCount = managerCount;
    }

    public int getApplyCount() {
        return applyCount;
    }

    public void setApplyCount(int applyCount) {
        this.applyCount = applyCount;
    }
}
