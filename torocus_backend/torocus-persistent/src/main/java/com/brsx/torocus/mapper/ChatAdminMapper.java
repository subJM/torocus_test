package com.brsx.torocus.mapper;

import com.brsx.torocus.model.chat.AdminChatConversationMember;
import com.brsx.torocus.model.chat.AdminChatConversationSummary;
import com.brsx.torocus.model.chat.AdminChatMessageReport;
import com.brsx.torocus.model.chat.AdminChatMessageView;
import com.brsx.torocus.model.chat.AdminChatStatistics;
import com.brsx.torocus.model.chat.AdminChatTrendData;
import com.brsx.torocus.model.chat.AdminChatReportTypeStats;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ChatAdminMapper {

    List<AdminChatConversationSummary> listConversationSummaries(@Param("keyword") String keyword,
                                                                 @Param("type") String type,
                                                                 @Param("startTime") Date startTime,
                                                                 @Param("endTime") Date endTime);

    AdminChatConversationSummary findConversationSummary(@Param("conversationId") Long conversationId);

    List<AdminChatConversationMember> listConversationMembers(@Param("conversationId") Long conversationId,
                                                               @Param("userId") Long userId,
                                                               @Param("role") String role,
                                                               @Param("muteStatus") String muteStatus);

    List<AdminChatMessageView> listMessages(@Param("conversationId") Long conversationId,
                                            @Param("senderId") Long senderId,
                                            @Param("messageType") String messageType,
                                            @Param("search") String search,
                                            @Param("startTime") Date startTime,
                                            @Param("endTime") Date endTime);

    AdminChatMessageReport findReportById(@Param("id") Long id);

    List<AdminChatMessageReport> listReports(@Param("status") String status,
                                             @Param("reporterId") Long reporterId,
                                             @Param("accusedUserId") Long accusedUserId,
                                             @Param("conversationId") Long conversationId,
                                             @Param("messageId") Long messageId,
                                             @Param("search") String search,
                                             @Param("startTime") Date startTime,
                                             @Param("endTime") Date endTime);

    int updateReportStatus(@Param("id") Long id,
                           @Param("status") String status,
                           @Param("resolution") String resolution,
                           @Param("handledBy") Long handledBy,
                           @Param("notifiedAt") Date notifiedAt,
                           @Param("notificationChannel") String notificationChannel,
                           @Param("notificationMessage") String notificationMessage);

    int deleteConversationMember(@Param("conversationId") Long conversationId,
                                 @Param("userId") Long userId);

    int updateMemberMute(@Param("conversationId") Long conversationId,
                         @Param("userId") Long userId,
                         @Param("mutedUntil") Date mutedUntil);

    int insertUserBlock(@Param("blockerId") Long blockerId,
                        @Param("blockedId") Long blockedId);

    int deleteUserBlock(@Param("blockerId") Long blockerId,
                        @Param("blockedId") Long blockedId);

    AdminChatStatistics getStatistics();

    List<AdminChatTrendData> getDailyTrend(@Param("startDate") Date startDate,
                                           @Param("endDate") Date endDate);

    List<AdminChatTrendData> getWeeklyTrend(@Param("startDate") Date startDate,
                                            @Param("endDate") Date endDate);

    List<AdminChatReportTypeStats> getReportTypeStats(@Param("startDate") Date startDate,
                                                       @Param("endDate") Date endDate);

    List<AdminChatMessageView> getAnomalousMessages(@Param("threshold") Long threshold,
                                                     @Param("timeWindow") Integer timeWindowMinutes);
}

