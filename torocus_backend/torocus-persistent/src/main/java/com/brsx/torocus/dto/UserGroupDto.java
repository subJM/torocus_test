package com.brsx.torocus.dto;

import com.brsx.torocus.model.Group;

import java.io.Serializable;

/**
 * @ClassName: UserGroupDto
 * @Author: yl
 * @CreateTime: 2020/7/27 0027 14:54
 * @Description:
 */
public class UserGroupDto extends Group implements Serializable {
    private static final long serialVersionUID = 1853773696610440879L;
    private Long groupId;
    private String qName;

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public String getqName() {
        return qName;
    }

    public void setqName(String qName) {
        this.qName = qName;
    }
}
