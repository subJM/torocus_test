package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatConversationMember", description = "어드민용 채팅방 멤버")
public class AdminChatConversationMember implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "대화방 ID")
    private Long conversationId;

    @ApiModelProperty(value = "사용자 ID")
    private Long userId;

    @ApiModelProperty(value = "역할 (OWNER/ADMIN/MEMBER)")
    private String role;

    @ApiModelProperty(value = "참여 시각")
    private Date joinedAt;

    @ApiModelProperty(value = "뮤트 해제 시각")
    private Date mutedUntil;

    @ApiModelProperty(value = "마지막 읽은 메시지 ID")
    private Long lastReadMessageId;

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Date getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Date joinedAt) {
        this.joinedAt = joinedAt;
    }

    public Date getMutedUntil() {
        return mutedUntil;
    }

    public void setMutedUntil(Date mutedUntil) {
        this.mutedUntil = mutedUntil;
    }

    public Long getLastReadMessageId() {
        return lastReadMessageId;
    }

    public void setLastReadMessageId(Long lastReadMessageId) {
        this.lastReadMessageId = lastReadMessageId;
    }
}

