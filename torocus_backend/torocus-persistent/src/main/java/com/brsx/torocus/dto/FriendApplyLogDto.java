package com.brsx.torocus.dto;

import com.brsx.torocus.model.UserApplyLog;

import java.io.Serializable;

/**
 * @ClassName: FriendApplyLogDto
 * @Author: yl
 * @CreateTime: 2020/7/27 0027 15:17
 * @Description:
 */
public class FriendApplyLogDto extends UserApplyLog implements Serializable {
    private static final long serialVersionUID = 4242867574514917634L;

    private String headimgurl;

    private String nickname;

    private Integer status;

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    @Override
    public Integer getStatus() {
        return status;
    }

    @Override
    public void setStatus(Integer status) {
        this.status = status;
    }
}
