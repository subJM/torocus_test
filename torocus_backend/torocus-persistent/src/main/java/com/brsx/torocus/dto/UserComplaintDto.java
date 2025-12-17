package com.brsx.torocus.dto;

import java.io.Serializable;

/**
 * @ClassName: UserComplaintDto
 * @Author: yl
 * @CreateTime: 2020/8/4 0004 15:28
 * @Description:
 */
public class UserComplaintDto implements Serializable {

    private static final long serialVersionUID = 6812757532284409515L;

    private Long id;

    private String name;

    private String nickName;

    private String content;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
