package com.brsx.torocus.dto;

import com.brsx.torocus.model.UserApplyLog;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @ClassName: FriendApplyLogDto
 * @Author: yl
 * @CreateTime: 2020/7/27 0027 15:17
 * @Description:
 */
public class GroupApplyLogDto extends UserApplyLog implements Serializable {
    private static final long serialVersionUID = 4242867574514917634L;

    @ApiModelProperty(value="頭像", name="headimgurl")
    private String headimgurl;

    @ApiModelProperty(value="昵称", name="nickName")
    private String nickName;

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }
}
