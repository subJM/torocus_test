package com.brsx.torocus.dto;

import com.brsx.torocus.model.GroupUnpushMsg;

import java.io.Serializable;

/**
 * @ClassName: ChatGroupUnpushLogDto
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 17:52
 * @Description:
 */
public class ChatGroupUnpushLogDto extends GroupUnpushMsg implements Serializable {
    private static final long serialVersionUID = 4037455043246038491L;
    private int groupMsgNum;

    private String groupName;

    private String headUrl;

    private String bigType;


    public int getGroupMsgNum() {
        return groupMsgNum;
    }

    public void setGroupMsgNum(int groupMsgNum) {
        this.groupMsgNum = groupMsgNum;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getHeadUrl() {
        return headUrl;
    }

    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }

    public String getBigType() {
        return bigType;
    }

    public void setBigType(String bigType) {
        this.bigType = bigType;
    }

}
