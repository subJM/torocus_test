package com.brsx.torocus.dto;

import com.brsx.torocus.model.GroupMembers;

import java.io.Serializable;

public class GroupMembersDto extends GroupMembers implements Serializable {

    private static final long serialVersionUID = -6519193708206295213L;

    private String memberNickName;

    private String userType;

    private String headUrl;

    public String getMemberNickName() {
        return memberNickName;
    }

    public void setMemberNickName(String memberNickName) {
        this.memberNickName = memberNickName;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getHeadUrl() {
        return headUrl;
    }

    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }
}
