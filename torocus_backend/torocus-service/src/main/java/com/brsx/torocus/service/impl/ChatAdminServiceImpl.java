package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.ChatAdminMapper;
import com.brsx.torocus.model.chat.AdminChatConversationMember;
import com.brsx.torocus.model.chat.AdminChatConversationSummary;
import com.brsx.torocus.model.chat.AdminChatMessageReport;
import com.brsx.torocus.model.chat.AdminChatMessageView;
import com.brsx.torocus.model.chat.AdminChatStatistics;
import com.brsx.torocus.model.chat.AdminChatTrendData;
import com.brsx.torocus.model.chat.AdminChatReportTypeStats;
import com.brsx.torocus.service.IChatAdminService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class ChatAdminServiceImpl implements IChatAdminService {

    @Resource
    private ChatAdminMapper chatAdminMapper;

    @Override
    public List<AdminChatConversationSummary> listConversationSummaries(String keyword, String type, Date startTime, Date endTime) {
        return chatAdminMapper.listConversationSummaries(keyword, type, startTime, endTime);
    }

    @Override
    public AdminChatConversationSummary findConversationSummary(Long conversationId) {
        return chatAdminMapper.findConversationSummary(conversationId);
    }

    @Override
    public List<AdminChatConversationMember> listConversationMembers(Long conversationId, Long userId, String role, String muteStatus) {
        return chatAdminMapper.listConversationMembers(conversationId, userId, role, muteStatus);
    }

    @Override
    public List<AdminChatMessageView> listMessages(Long conversationId, Long senderId, String messageType, String search, Date startTime, Date endTime) {
        return chatAdminMapper.listMessages(conversationId, senderId, messageType, search, startTime, endTime);
    }

    @Override
    public AdminChatMessageReport getReportById(Long id) {
        return chatAdminMapper.findReportById(id);
    }

    @Override
    public List<AdminChatMessageReport> listReports(String status, Long reporterId, Long accusedUserId, Long conversationId, Long messageId, String search, Date startTime, Date endTime) {
        return chatAdminMapper.listReports(status, reporterId, accusedUserId, conversationId, messageId, search, startTime, endTime);
    }

    @Override
    public boolean updateReportStatus(Long id,
                                      String status,
                                      String resolution,
                                      Long handledBy,
                                      Date notifiedAt,
                                      String notificationChannel,
                                      String notificationMessage) {
        return chatAdminMapper.updateReportStatus(id, status, resolution, handledBy, notifiedAt, notificationChannel, notificationMessage) > 0;
    }

    @Override
    public boolean kickMember(Long conversationId, Long userId) {
        return chatAdminMapper.deleteConversationMember(conversationId, userId) > 0;
    }

    @Override
    public boolean muteMember(Long conversationId, Long userId, Date mutedUntil) {
        return chatAdminMapper.updateMemberMute(conversationId, userId, mutedUntil) > 0;
    }

    @Override
    public boolean blockUser(Long blockerId, Long blockedId) {
        return chatAdminMapper.insertUserBlock(blockerId, blockedId) > 0;
    }

    @Override
    public boolean unblockUser(Long blockerId, Long blockedId) {
        return chatAdminMapper.deleteUserBlock(blockerId, blockedId) > 0;
    }

    @Override
    public AdminChatStatistics getStatistics() {
        return chatAdminMapper.getStatistics();
    }

    @Override
    public List<AdminChatTrendData> getDailyTrend(Date startDate, Date endDate) {
        return chatAdminMapper.getDailyTrend(startDate, endDate);
    }

    @Override
    public List<AdminChatTrendData> getWeeklyTrend(Date startDate, Date endDate) {
        return chatAdminMapper.getWeeklyTrend(startDate, endDate);
    }

    @Override
    public List<AdminChatReportTypeStats> getReportTypeStats(Date startDate, Date endDate) {
        return chatAdminMapper.getReportTypeStats(startDate, endDate);
    }

    @Override
    public List<AdminChatMessageView> getAnomalousMessages(Long threshold, Integer timeWindowMinutes) {
        return chatAdminMapper.getAnomalousMessages(threshold, timeWindowMinutes);
    }
}

