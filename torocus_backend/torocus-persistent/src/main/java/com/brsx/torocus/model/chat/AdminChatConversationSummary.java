package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatConversationSummary", description = "어드민용 채팅방 요약")
public class AdminChatConversationSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "대화방 ID")
    private Long conversationId;

    @ApiModelProperty(value = "대화방 유형 (DIRECT/GROUP)")
    private String type;

    @ApiModelProperty(value = "대화방 제목")
    private String title;

    @ApiModelProperty(value = "대화방 아바타 URL")
    private String avatarUrl;

    @ApiModelProperty(value = "생성자 ID")
    private Long createdBy;

    @ApiModelProperty(value = "생성 시각")
    private Date createdAt;

    @ApiModelProperty(value = "갱신 시각")
    private Date updatedAt;

    @ApiModelProperty(value = "참여자 수")
    private Integer participantCount;

    @ApiModelProperty(value = "미읽음 메시지 수 합계")
    private Integer unreadCount;

    @ApiModelProperty(value = "총 메시지 수")
    private Integer totalMessageCount;

    @ApiModelProperty(value = "마지막 메시지 ID")
    private Long lastMessageId;

    @ApiModelProperty(value = "마지막 메시지 발신자")
    private Long lastMessageSenderId;

    @ApiModelProperty(value = "마지막 메시지 타입")
    private String lastMessageType;

    @ApiModelProperty(value = "마지막 메시지 본문 (프리뷰)")
    private String lastMessagePreview;

    @ApiModelProperty(value = "마지막 메시지 전송 시각")
    private Date lastMessageAt;

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getParticipantCount() {
        return participantCount;
    }

    public void setParticipantCount(Integer participantCount) {
        this.participantCount = participantCount;
    }

    public Integer getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(Integer unreadCount) {
        this.unreadCount = unreadCount;
    }

    public Integer getTotalMessageCount() {
        return totalMessageCount;
    }

    public void setTotalMessageCount(Integer totalMessageCount) {
        this.totalMessageCount = totalMessageCount;
    }

    public Long getLastMessageId() {
        return lastMessageId;
    }

    public void setLastMessageId(Long lastMessageId) {
        this.lastMessageId = lastMessageId;
    }

    public Long getLastMessageSenderId() {
        return lastMessageSenderId;
    }

    public void setLastMessageSenderId(Long lastMessageSenderId) {
        this.lastMessageSenderId = lastMessageSenderId;
    }

    public String getLastMessageType() {
        return lastMessageType;
    }

    public void setLastMessageType(String lastMessageType) {
        this.lastMessageType = lastMessageType;
    }

    public String getLastMessagePreview() {
        return lastMessagePreview;
    }

    public void setLastMessagePreview(String lastMessagePreview) {
        this.lastMessagePreview = lastMessagePreview;
    }

    public Date getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(Date lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }
}

