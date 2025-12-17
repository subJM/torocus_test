package com.brsx.torocus.service;

import com.brsx.torocus.model.chat.AdminChatConversationMember;
import com.brsx.torocus.model.chat.AdminChatConversationSummary;
import com.brsx.torocus.model.chat.AdminChatMessageReport;
import com.brsx.torocus.model.chat.AdminChatMessageView;
import com.brsx.torocus.model.chat.AdminChatStatistics;
import com.brsx.torocus.model.chat.AdminChatTrendData;
import com.brsx.torocus.model.chat.AdminChatReportTypeStats;

import java.util.Date;
import java.util.List;

public interface IChatAdminService {

    List<AdminChatConversationSummary> listConversationSummaries(String keyword, String type, Date startTime, Date endTime);

    AdminChatConversationSummary findConversationSummary(Long conversationId);

    List<AdminChatConversationMember> listConversationMembers(Long conversationId, Long userId, String role, String muteStatus);

    List<AdminChatMessageView> listMessages(Long conversationId, Long senderId, String messageType, String search, Date startTime, Date endTime);

    AdminChatMessageReport getReportById(Long id);

    List<AdminChatMessageReport> listReports(String status, Long reporterId, Long accusedUserId, Long conversationId, Long messageId, String search, Date startTime, Date endTime);

    boolean updateReportStatus(Long id,
                               String status,
                               String resolution,
                               Long handledBy,
                               Date notifiedAt,
                               String notificationChannel,
                               String notificationMessage);

    boolean kickMember(Long conversationId, Long userId);

    boolean muteMember(Long conversationId, Long userId, Date mutedUntil);

    boolean blockUser(Long blockerId, Long blockedId);

    boolean unblockUser(Long blockerId, Long blockedId);

    AdminChatStatistics getStatistics();

    List<AdminChatTrendData> getDailyTrend(Date startDate, Date endDate);

    List<AdminChatTrendData> getWeeklyTrend(Date startDate, Date endDate);

    List<AdminChatReportTypeStats> getReportTypeStats(Date startDate, Date endDate);

    List<AdminChatMessageView> getAnomalousMessages(Long threshold, Integer timeWindowMinutes);
}

