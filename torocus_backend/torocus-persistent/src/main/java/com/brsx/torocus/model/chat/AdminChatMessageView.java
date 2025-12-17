package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatMessageView", description = "어드민용 메시지 조회 모델")
public class AdminChatMessageView implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "메시지 ID")
    private Long id;

    @ApiModelProperty(value = "대화방 ID")
    private Long conversationId;

    @ApiModelProperty(value = "발신자 ID")
    private Long senderId;

    @ApiModelProperty(value = "메시지 타입")
    private String messageType;

    @ApiModelProperty(value = "메시지 콘텐츠")
    private String content;

    @ApiModelProperty(value = "미디어 URI")
    private String mediaUri;

    @ApiModelProperty(value = "발신 시각")
    private Date createdAt;

    @ApiModelProperty(value = "전달 완료 수")
    private Integer deliveredCount;

    @ApiModelProperty(value = "읽음 수")
    private Integer readCount;

    @ApiModelProperty(value = "수신 대상 수")
    private Integer audienceCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMediaUri() {
        return mediaUri;
    }

    public void setMediaUri(String mediaUri) {
        this.mediaUri = mediaUri;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getDeliveredCount() {
        return deliveredCount;
    }

    public void setDeliveredCount(Integer deliveredCount) {
        this.deliveredCount = deliveredCount;
    }

    public Integer getReadCount() {
        return readCount;
    }

    public void setReadCount(Integer readCount) {
        this.readCount = readCount;
    }

    public Integer getAudienceCount() {
        return audienceCount;
    }

    public void setAudienceCount(Integer audienceCount) {
        this.audienceCount = audienceCount;
    }
}

