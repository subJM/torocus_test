package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatMessageReport;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChatReportRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public Long insert(ChatMessageReport report) {
        String sql = "INSERT INTO chat_message_report(conversation_id, message_id, reporter_id, accused_user_id, reason, evidence, status, created_at) " +
                "VALUES (:conversationId, :messageId, :reporterId, :accusedUserId, :reason, :evidence, :status, :createdAt)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("conversationId", report.getConversationId())
                .addValue("messageId", report.getMessageId())
                .addValue("reporterId", report.getReporterId())
                .addValue("accusedUserId", report.getAccusedUserId())
                .addValue("reason", report.getReason())
                .addValue("evidence", report.getEvidence())
                .addValue("status", report.getStatus())
                .addValue("createdAt", Timestamp.from(report.getCreatedAt()));
        jdbcTemplate.update(sql, params);
        return jdbcTemplate.getJdbcTemplate().queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public Optional<ChatMessageReport> findById(Long id) {
        String sql = "SELECT id, conversation_id, message_id, reporter_id, accused_user_id, reason, evidence, status, created_at, handled_at, handled_by, resolution " +
                "FROM chat_message_report WHERE id = :id";
        List<ChatMessageReport> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), new ChatMessageReportRowMapper());
        return results.stream().findFirst();
    }

    public void updateStatus(Long id, String status, String resolution, Long handledBy, Instant handledAt) {
        String sql = "UPDATE chat_message_report SET status = :status, resolution = :resolution, handled_by = :handledBy, handled_at = :handledAt WHERE id = :id";
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("status", status)
                .addValue("resolution", resolution)
                .addValue("handledBy", handledBy)
                .addValue("handledAt", handledAt != null ? Timestamp.from(handledAt) : null)
                .addValue("id", id));
    }

    private static class ChatMessageReportRowMapper implements RowMapper<ChatMessageReport> {
        @Override
        public ChatMessageReport mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp handledTs = rs.getTimestamp("handled_at");
            return ChatMessageReport.builder()
                    .id(rs.getLong("id"))
                    .conversationId(rs.getLong("conversation_id"))
                    .messageId(rs.getLong("message_id"))
                    .reporterId(rs.getLong("reporter_id"))
                    .accusedUserId(rs.getObject("accused_user_id") != null ? rs.getLong("accused_user_id") : null)
                    .reason(rs.getString("reason"))
                    .evidence(rs.getString("evidence"))
                    .status(rs.getString("status"))
                    .createdAt(rs.getTimestamp("created_at").toInstant())
                    .handledAt(handledTs != null ? handledTs.toInstant() : null)
                    .handledBy(rs.getObject("handled_by") != null ? rs.getLong("handled_by") : null)
                    .resolution(rs.getString("resolution"))
                    .build();
        }
    }
}
