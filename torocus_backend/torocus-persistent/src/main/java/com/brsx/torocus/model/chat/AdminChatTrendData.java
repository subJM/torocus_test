package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatTrendData", description = "채팅 트렌드 데이터")
public class AdminChatTrendData implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "날짜")
    private Date date;

    @ApiModelProperty(value = "메시지 수")
    private Long messageCount;

    @ApiModelProperty(value = "대화방 수")
    private Long conversationCount;

    @ApiModelProperty(value = "신고 수")
    private Long reportCount;

    @ApiModelProperty(value = "신고 처리 수")
    private Long resolvedReportCount;

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Long getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Long messageCount) {
        this.messageCount = messageCount;
    }

    public Long getConversationCount() {
        return conversationCount;
    }

    public void setConversationCount(Long conversationCount) {
        this.conversationCount = conversationCount;
    }

    public Long getReportCount() {
        return reportCount;
    }

    public void setReportCount(Long reportCount) {
        this.reportCount = reportCount;
    }

    public Long getResolvedReportCount() {
        return resolvedReportCount;
    }

    public void setResolvedReportCount(Long resolvedReportCount) {
        this.resolvedReportCount = resolvedReportCount;
    }
}

