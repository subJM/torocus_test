package com.brsx.torocus.dto;

import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserFriend;

import java.io.Serializable;

/**
 * @ClassName: UserFriendDto
 * @Author: yl
 * @CreateTime: 2020/7/27 0027 14:29
 * @Description:
 */
public class UserFriendDto extends UserFriend implements Serializable {

    private static final long serialVersionUID = -3491830465556171221L;

    private String nickName;

    private String headimgurl;

    private Integer sex;

    private Integer isFriend;

    private String signature;

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public Integer getIsFriend() {
        return isFriend;
    }

    public void setIsFriend(Integer isFriend) {
        this.isFriend = isFriend;
    }
}
