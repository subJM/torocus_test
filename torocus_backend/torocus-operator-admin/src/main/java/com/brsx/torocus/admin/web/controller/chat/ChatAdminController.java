package com.brsx.torocus.admin.web.controller.chat;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.admin.web.BaseController;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.chat.AdminChatConversationMember;
import com.brsx.torocus.model.chat.AdminChatConversationSummary;
import com.brsx.torocus.model.chat.AdminChatMessageReport;
import com.brsx.torocus.model.chat.AdminChatMessageView;
import com.brsx.torocus.model.chat.AdminChatStatistics;
import com.brsx.torocus.model.chat.AdminChatTrendData;
import com.brsx.torocus.model.chat.AdminChatReportTypeStats;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserPushLog;
import com.brsx.torocus.service.IChatAdminService;
import com.brsx.torocus.service.IUserPushLogService;
import com.brsx.torocus.service.IUserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping(path = {"/admin/chat", "/admin/admin/chat"})
@Api(value = "AdminChatController", tags = "채팅 어드민 API")
@Validated
public class ChatAdminController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(ChatAdminController.class);

    @Autowired
    private IChatAdminService chatAdminService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IUserPushLogService userPushLogService;

    @GetMapping("/conversations")
    @ApiOperation(value = "대화방 목록", httpMethod = "GET")
    public Object listConversations(@RequestParam(defaultValue = "1") int pageNo,
                                    @RequestParam(defaultValue = "20") int pageSize,
                                    @ApiParam(value = "검색 키워드(방 제목/ID)") @RequestParam(required = false) String keyword,
                                    @ApiParam(value = "대화방 타입") @RequestParam(required = false) String type,
                                    @ApiParam(value = "시작 시간", example = "2024-01-01") @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                    @ApiParam(value = "종료 시간", example = "2024-01-31") @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 20;
            }

            PageHelper.startPage(pageNo, pageSize);
            List<AdminChatConversationSummary> list = chatAdminService.listConversationSummaries(keyword, type, startDate, endDate);
            PageInfo<AdminChatConversationSummary> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error("Failed to fetch conversation list", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/conversations/{conversationId}/overview")
    @ApiOperation(value = "대화방 요약 조회", httpMethod = "GET")
    public Object conversationOverview(@PathVariable Long conversationId) {
        try {
            AdminChatConversationSummary summary = chatAdminService.findConversationSummary(conversationId);
            return MsgUtil.success(summary);
        } catch (Exception e) {
            logger.error("Failed to fetch conversation summary for {}", conversationId, e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/conversations/{conversationId}/members")
    @ApiOperation(value = "대화방 멤버 리스트", httpMethod = "GET")
    public Object conversationMembers(@PathVariable Long conversationId,
                                       @ApiParam(value = "사용자 ID") @RequestParam(required = false) Long userId,
                                       @ApiParam(value = "역할 (OWNER/MEMBER)") @RequestParam(required = false) String role,
                                       @ApiParam(value = "뮤트 상태 (MUTED/NOT_MUTED)") @RequestParam(required = false) String muteStatus) {
        try {
            List<AdminChatConversationMember> members = chatAdminService.listConversationMembers(conversationId, userId, role, muteStatus);
            return MsgUtil.success(members);
        } catch (Exception e) {
            logger.error("Failed to fetch conversation members for {}", conversationId, e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/conversations/{conversationId}/messages")
    @ApiOperation(value = "메시지 리스트", httpMethod = "GET")
    public Object conversationMessages(@PathVariable Long conversationId,
                                       @RequestParam(defaultValue = "1") int pageNo,
                                       @RequestParam(defaultValue = "50") int pageSize,
                                       @ApiParam(value = "발신자 ID") @RequestParam(required = false) Long senderId,
                                       @ApiParam(value = "메시지 타입") @RequestParam(required = false) String messageType,
                                       @ApiParam(value = "내용 검색 키워드") @RequestParam(required = false) String search,
                                       @ApiParam(value = "시작 시각") @RequestParam(required = false) Long startTime,
                                       @ApiParam(value = "종료 시각") @RequestParam(required = false) Long endTime) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 50;
            }

            Date start = startTime != null ? new Date(startTime) : null;
            Date end = endTime != null ? new Date(endTime) : null;

            PageHelper.startPage(pageNo, pageSize);
            List<AdminChatMessageView> list = chatAdminService.listMessages(conversationId, senderId,
                    messageType, search, start, end);
            PageInfo<AdminChatMessageView> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error("Failed to fetch messages for {}", conversationId, e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/reports")
    @ApiOperation(value = "신고 리스트", httpMethod = "GET")
    public Object reports(@RequestParam(defaultValue = "1") int pageNo,
                          @RequestParam(defaultValue = "20") int pageSize,
                          @ApiParam(value = "상태") @RequestParam(required = false) String status,
                          @ApiParam(value = "신고자 ID") @RequestParam(required = false) Long reporterId,
                          @ApiParam(value = "피신고자 ID") @RequestParam(required = false) Long accusedUserId,
                          @ApiParam(value = "대화방 ID") @RequestParam(required = false) Long conversationId,
                          @ApiParam(value = "메시지 ID") @RequestParam(required = false) Long messageId,
                          @ApiParam(value = "검색 키워드") @RequestParam(required = false) String search,
                          @ApiParam(value = "시작 시각") @RequestParam(required = false) Long startTime,
                          @ApiParam(value = "종료 시각") @RequestParam(required = false) Long endTime) {
        try {
            if (pageNo <= 0) {
                pageNo = 1;
            }
            if (pageSize <= 0) {
                pageSize = 20;
            }

            Date start = startTime != null ? new Date(startTime) : null;
            Date end = endTime != null ? new Date(endTime) : null;

            PageHelper.startPage(pageNo, pageSize);
            List<AdminChatMessageReport> list = chatAdminService.listReports(status, reporterId, accusedUserId,
                    conversationId, messageId, search, start, end);
            PageInfo<AdminChatMessageReport> page = new PageInfo<>(list);
            JSONObject result = new JSONObject();
            result.put("total", page.getTotal());
            result.put("pageSize", page.getPageSize());
            result.put("totalPage", page.getPages());
            result.put("list", page.getList());
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error("Failed to fetch reports", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/statistics")
    @ApiOperation(value = "채팅 통계 조회", httpMethod = "GET")
    public Object getStatistics() {
        try {
            AdminChatStatistics statistics = chatAdminService.getStatistics();
            return MsgUtil.success(statistics);
        } catch (Exception e) {
            logger.error("Failed to fetch statistics", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/statistics/trend/daily")
    @ApiOperation(value = "일별 트렌드 조회", httpMethod = "GET")
    public Object getDailyTrend(@ApiParam(value = "시작 날짜", example = "2024-01-01") @RequestParam(required = false)
                                @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                @ApiParam(value = "종료 날짜", example = "2024-01-31") @RequestParam(required = false)
                                @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            if (startDate == null) {
                startDate = new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000);
            }
            if (endDate == null) {
                endDate = new Date();
            }
            List<AdminChatTrendData> trend = chatAdminService.getDailyTrend(startDate, endDate);
            return MsgUtil.success(trend);
        } catch (Exception e) {
            logger.error("Failed to fetch daily trend", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/statistics/trend/weekly")
    @ApiOperation(value = "주별 트렌드 조회", httpMethod = "GET")
    public Object getWeeklyTrend(@ApiParam(value = "시작 날짜", example = "2024-01-01") @RequestParam(required = false)
                                 @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                 @ApiParam(value = "종료 날짜", example = "2024-01-31") @RequestParam(required = false)
                                 @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            if (startDate == null) {
                startDate = new Date(System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000);
            }
            if (endDate == null) {
                endDate = new Date();
            }
            List<AdminChatTrendData> trend = chatAdminService.getWeeklyTrend(startDate, endDate);
            return MsgUtil.success(trend);
        } catch (Exception e) {
            logger.error("Failed to fetch weekly trend", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/statistics/reports/by-type")
    @ApiOperation(value = "신고 유형별 통계", httpMethod = "GET")
    public Object getReportTypeStats(@ApiParam(value = "시작 날짜", example = "2024-01-01") @RequestParam(required = false)
                                     @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                     @ApiParam(value = "종료 날짜", example = "2024-01-31") @RequestParam(required = false)
                                     @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            if (startDate == null) {
                startDate = new Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000);
            }
            if (endDate == null) {
                endDate = new Date();
            }
            List<AdminChatReportTypeStats> stats = chatAdminService.getReportTypeStats(startDate, endDate);
            return MsgUtil.success(stats);
        } catch (Exception e) {
            logger.error("Failed to fetch report type statistics", e);
        }
        return MsgUtil.failure();
    }

    @GetMapping("/statistics/anomalies")
    @ApiOperation(value = "이상 징후 메시지 조회", httpMethod = "GET")
    public Object getAnomalousMessages(@ApiParam(value = "임계값 (메시지 수)", defaultValue = "50") @RequestParam(defaultValue = "50") Long threshold,
                                       @ApiParam(value = "시간 창 (분)", defaultValue = "60") @RequestParam(defaultValue = "60") Integer timeWindowMinutes) {
        try {
            List<AdminChatMessageView> anomalies = chatAdminService.getAnomalousMessages(threshold, timeWindowMinutes);
            return MsgUtil.success(anomalies);
        } catch (Exception e) {
            logger.error("Failed to fetch anomalous messages", e);
        }
        return MsgUtil.failure();
    }

    @PostMapping("/reports/{reportId}/resolve")
    @ApiOperation(value = "신고 처리", httpMethod = "POST")
    public Object resolveReport(@PathVariable Long reportId,
                                @RequestBody @Valid ResolveReportRequest request) {
        try {
            if (!ALLOWED_REPORT_STATUSES.contains(request.getStatus())) {
                return MsgUtil.failure("INVALID_STATUS");
            }
            Long adminId = getCurrentUserIdPc();
            Date notifiedAt = null;
            String notificationChannel = null;
            String notificationMessage = null;
            if (Boolean.TRUE.equals(request.getNotifyReporter())) {
                notifiedAt = new Date();
                notificationChannel = StringUtils.defaultIfBlank(request.getNotificationChannel(), "ADMIN_MANUAL");
                if (StringUtils.isBlank(request.getNotificationMessage())) {
                    return MsgUtil.failure("NOTIFICATION_MESSAGE_REQUIRED");
                }
                notificationMessage = request.getNotificationMessage();
            }

            // 신고 정보 조회 (신고자 ID 확인용)
            AdminChatMessageReport report = chatAdminService.getReportById(reportId);
            if (report == null) {
                return MsgUtil.failure("REPORT_NOT_FOUND");
            }

            boolean updated = chatAdminService.updateReportStatus(reportId, request.getStatus(), request.getResolution(), adminId,
                    notifiedAt, notificationChannel, notificationMessage);
            if (updated) {
                // 알림 발송 처리
                if (Boolean.TRUE.equals(request.getNotifyReporter()) && report.getReporterId() != null) {
                    sendNotificationToReporter(report.getReporterId(), notificationChannel, notificationMessage);
                }
                return MsgUtil.success();
            }
            return MsgUtil.failure("NOTHING_UPDATED");
        } catch (Exception e) {
            logger.error("Failed to resolve report {}", reportId, e);
        }
        return MsgUtil.failure();
    }

    @PostMapping("/conversations/{conversationId}/members/{userId}/kick")
    @ApiOperation(value = "멤버 추방", httpMethod = "POST")
    public Object kickMember(@PathVariable Long conversationId,
                             @PathVariable Long userId) {
        try {
            boolean success = chatAdminService.kickMember(conversationId, userId);
            if (success) {
                return MsgUtil.success();
            }
            return MsgUtil.failure("MEMBER_NOT_FOUND");
        } catch (Exception e) {
            logger.error("Failed to kick member {} from conversation {}", userId, conversationId, e);
        }
        return MsgUtil.failure();
    }

    @PostMapping("/conversations/{conversationId}/members/{userId}/mute")
    @ApiOperation(value = "멤버 뮤트", httpMethod = "POST")
    public Object muteMember(@PathVariable Long conversationId,
                             @PathVariable Long userId,
                             @RequestBody @Valid MuteRequest request) {
        try {
            Date mutedUntil = request.getMutedUntil() != null ? new Date(request.getMutedUntil()) : null;
            boolean success = chatAdminService.muteMember(conversationId, userId, mutedUntil);
            if (success) {
                return MsgUtil.success();
            }
            return MsgUtil.failure("MEMBER_NOT_FOUND");
        } catch (Exception e) {
            logger.error("Failed to mute member {} in conversation {}", userId, conversationId, e);
        }
        return MsgUtil.failure();
    }

    @DeleteMapping("/conversations/{conversationId}/members/{userId}/mute")
    @ApiOperation(value = "멤버 뮤트 해제", httpMethod = "DELETE")
    public Object unmuteMember(@PathVariable Long conversationId,
                               @PathVariable Long userId) {
        try {
            boolean success = chatAdminService.muteMember(conversationId, userId, null);
            if (success) {
                return MsgUtil.success();
            }
            return MsgUtil.failure("MEMBER_NOT_FOUND");
        } catch (Exception e) {
            logger.error("Failed to unmute member {} in conversation {}", userId, conversationId, e);
        }
        return MsgUtil.failure();
    }

    @PostMapping("/block")
    @ApiOperation(value = "사용자 차단", httpMethod = "POST")
    public Object blockUser(@RequestBody @Valid BlockRequest request) {
        try {
            if (request.getBlockerId().equals(request.getBlockedId())) {
                return MsgUtil.failure("CANNOT_BLOCK_SELF");
            }
            boolean success = chatAdminService.blockUser(request.getBlockerId(), request.getBlockedId());
            if (success) {
                return MsgUtil.success();
            }
            return MsgUtil.failure("BLOCK_FAILED");
        } catch (Exception e) {
            logger.error("Failed to block user {} by {}", request.getBlockedId(), request.getBlockerId(), e);
        }
        return MsgUtil.failure();
    }

    @DeleteMapping("/block")
    @ApiOperation(value = "사용자 차단 해제", httpMethod = "DELETE")
    public Object unblockUser(@ApiParam(value = "차단자 ID", required = true) @RequestParam Long blockerId,
                              @ApiParam(value = "차단 해제 대상 ID", required = true) @RequestParam Long blockedId) {
        try {
            boolean success = chatAdminService.unblockUser(blockerId, blockedId);
            if (success) {
                return MsgUtil.success();
            }
            return MsgUtil.failure("BLOCK_NOT_FOUND");
        } catch (Exception e) {
            logger.error("Failed to unblock user {} by {}", blockedId, blockerId, e);
        }
        return MsgUtil.failure();
    }

    private static final Set<String> ALLOWED_REPORT_STATUSES = new HashSet<>(Arrays.asList("PENDING", "RESOLVED", "REJECTED"));

    public static class ResolveReportRequest {
        @NotBlank
        private String status;
        private String resolution;

        private Boolean notifyReporter;

        @Size(max = 64)
        private String notificationChannel;

        @Size(max = 500)
        private String notificationMessage;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getResolution() {
            return resolution;
        }

        public void setResolution(String resolution) {
            this.resolution = resolution;
        }

        public Boolean getNotifyReporter() {
            return notifyReporter;
        }

        public void setNotifyReporter(Boolean notifyReporter) {
            this.notifyReporter = notifyReporter;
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

    public static class MuteRequest {
        @NotNull
        private Long mutedUntil;

        public Long getMutedUntil() {
            return mutedUntil;
        }

        public void setMutedUntil(Long mutedUntil) {
            this.mutedUntil = mutedUntil;
        }
    }

    /**
     * 신고자에게 알림 발송
     */
    private void sendNotificationToReporter(Long reporterId, String notificationChannel, String notificationMessage) {
        try {
            User reporter = userService.getById(String.valueOf(reporterId));
            if (reporter == null) {
                logger.warn("Reporter not found: {}", reporterId);
                return;
            }

            if ("SYSTEM_MESSAGE".equals(notificationChannel)) {
                // 푸시 알림 발송 (UserPushLog에 기록하면 SendPushTask가 자동으로 처리)
                UserPushLog pushLog = new UserPushLog();
                pushLog.setUid(reporterId);
                pushLog.setContent(notificationMessage);
                pushLog.setStatus(1);
                pushLog.setGmtCreate(new Date());
                pushLog.setGmtModified(new Date());
                userPushLogService.create(pushLog);
                logger.info("Push notification sent to reporter {}: {}", reporterId, notificationMessage);
            } else if ("EMAIL".equals(notificationChannel)) {
                // 이메일 발송 (추후 구현)
                logger.info("Email notification to reporter {} (not implemented): {}", reporterId, notificationMessage);
            } else if ("ADMIN_MANUAL".equals(notificationChannel)) {
                // 수동 알림 (로그만 남김)
                logger.info("Manual notification recorded for reporter {}: {}", reporterId, notificationMessage);
            }
        } catch (Exception e) {
            logger.error("Failed to send notification to reporter {}", reporterId, e);
        }
    }

    public static class BlockRequest {
        @NotNull
        private Long blockerId;
        @NotNull
        private Long blockedId;

        public Long getBlockerId() {
            return blockerId;
        }

        public void setBlockerId(Long blockerId) {
            this.blockerId = blockerId;
        }

        public Long getBlockedId() {
            return blockedId;
        }

        public void setBlockedId(Long blockedId) {
            this.blockedId = blockedId;
        }
    }
}

