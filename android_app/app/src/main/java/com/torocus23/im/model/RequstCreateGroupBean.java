package com.torocus23.im.model;

import java.util.ArrayList;

public class RequstCreateGroupBean {
    private String groupName;
    private ArrayList<String> memberIds;

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public ArrayList<String> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(ArrayList<String> memberIds) {
        this.memberIds = memberIds;
    }
}
