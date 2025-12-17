package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatMessageReport", description = "어드민용 채팅 신고")
public class AdminChatMessageReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "신고 ID")
    private Long id;

    @ApiModelProperty(value = "대화방 ID")
    private Long conversationId;

    @ApiModelProperty(value = "메시지 ID")
    private Long messageId;

    @ApiModelProperty(value = "신고자 ID")
    private Long reporterId;

    @ApiModelProperty(value = "피신고자 ID")
    private Long accusedUserId;

    @ApiModelProperty(value = "사유")
    private String reason;

    @ApiModelProperty(value = "증빙 자료")
    private String evidence;

    @ApiModelProperty(value = "상태 (PENDING/RESOLVED/REJECTED)")
    private String status;

    @ApiModelProperty(value = "신고 시각")
    private Date createdAt;

    @ApiModelProperty(value = "처리 시각")
    private Date handledAt;

    @ApiModelProperty(value = "처리자 ID")
    private Long handledBy;

    @ApiModelProperty(value = "처리 결과")
    private String resolution;

    @ApiModelProperty(value = "알림 발송 시각")
    private Date notifiedAt;

    @ApiModelProperty(value = "알림 채널")
    private String notificationChannel;

    @ApiModelProperty(value = "알림 메시지")
    private String notificationMessage;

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

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public void setReporterId(Long reporterId) {
        this.reporterId = reporterId;
    }

    public Long getAccusedUserId() {
        return accusedUserId;
    }

    public void setAccusedUserId(Long accusedUserId) {
        this.accusedUserId = accusedUserId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getEvidence() {
        return evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = evidence;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(Date handledAt) {
        this.handledAt = handledAt;
    }

    public Long getHandledBy() {
        return handledBy;
    }

    public void setHandledBy(Long handledBy) {
        this.handledBy = handledBy;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public Date getNotifiedAt() {
        return notifiedAt;
    }

    public void setNotifiedAt(Date notifiedAt) {
        this.notifiedAt = notifiedAt;
    }

    public String getNotificationChannel() {
        return notificationChannel;
    }

    public void setNotificationChannel(String notificationChannel) {
        this.notificationChannel = notificationChannel;
    }

    public String getNotificationMessage() {
        return notificationMessage;
    }

    public void setNotificationMessage(String notificationMessage) {
        this.notificationMessage = notificationMessage;
    }
}

