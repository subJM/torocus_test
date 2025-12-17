package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "AdminChatStatistics", description = "채팅 통계 데이터")
public class AdminChatStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "활성 대화방 수")
    private Long activeConversations;

    @ApiModelProperty(value = "전체 대화방 수")
    private Long totalConversations;

    @ApiModelProperty(value = "오늘 메시지 수")
    private Long todayMessages;

    @ApiModelProperty(value = "주간 메시지 수")
    private Long weeklyMessages;

    @ApiModelProperty(value = "월간 메시지 수")
    private Long monthlyMessages;

    @ApiModelProperty(value = "신고 처리율 (%)")
    private Double reportResolutionRate;

    @ApiModelProperty(value = "대기 중인 신고 수")
    private Long pendingReports;

    @ApiModelProperty(value = "처리된 신고 수")
    private Long resolvedReports;

    @ApiModelProperty(value = "차단된 사용자 수")
    private Long blockedUsers;

    @ApiModelProperty(value = "뮤트된 멤버 수")
    private Long mutedMembers;

    // Getters and Setters
    public Long getActiveConversations() {
        return activeConversations;
    }

    public void setActiveConversations(Long activeConversations) {
        this.activeConversations = activeConversations;
    }

    public Long getTotalConversations() {
        return totalConversations;
    }

    public void setTotalConversations(Long totalConversations) {
        this.totalConversations = totalConversations;
    }

    public Long getTodayMessages() {
        return todayMessages;
    }

    public void setTodayMessages(Long todayMessages) {
        this.todayMessages = todayMessages;
    }

    public Long getWeeklyMessages() {
        return weeklyMessages;
    }

    public void setWeeklyMessages(Long weeklyMessages) {
        this.weeklyMessages = weeklyMessages;
    }

    public Long getMonthlyMessages() {
        return monthlyMessages;
    }

    public void setMonthlyMessages(Long monthlyMessages) {
        this.monthlyMessages = monthlyMessages;
    }

    public Double getReportResolutionRate() {
        return reportResolutionRate;
    }

    public void setReportResolutionRate(Double reportResolutionRate) {
        this.reportResolutionRate = reportResolutionRate;
    }

    public Long getPendingReports() {
        return pendingReports;
    }

    public void setPendingReports(Long pendingReports) {
        this.pendingReports = pendingReports;
    }

    public Long getResolvedReports() {
        return resolvedReports;
    }

    public void setResolvedReports(Long resolvedReports) {
        this.resolvedReports = resolvedReports;
    }

    public Long getBlockedUsers() {
        return blockedUsers;
    }

    public void setBlockedUsers(Long blockedUsers) {
        this.blockedUsers = blockedUsers;
    }

    public Long getMutedMembers() {
        return mutedMembers;
    }

    public void setMutedMembers(Long mutedMembers) {
        this.mutedMembers = mutedMembers;
    }
}

