package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatConversation;
import com.brsx.torocus.chat.domain.ChatConversationSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChatConversationRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<ChatConversation> MAPPER = new ChatConversationRowMapper();

    private static final RowMapper<ChatConversationSummary> SUMMARY_MAPPER = new ChatConversationSummaryRowMapper();

    public Optional<ChatConversation> findById(Long id) {
        List<ChatConversation> results = jdbcTemplate.query(
                "SELECT id, type, title, avatar_url, created_by, created_at, updated_at FROM chat_conversation WHERE id = :id",
                new MapSqlParameterSource("id", id), MAPPER
        );
        return results.stream().findFirst();
    }

    public List<ChatConversation> findByUser(Long userId) {
        String sql = "SELECT c.id, c.type, c.title, c.avatar_url, c.created_by, c.created_at, c.updated_at " +
                "FROM chat_conversation c JOIN chat_conversation_member m ON c.id = m.conversation_id " +
                "WHERE m.user_id = :userId ORDER BY c.updated_at DESC";
        return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId), MAPPER);
    }

    public List<ChatConversationSummary> findSummariesByUser(Long userId) {
        String sql = "WITH last_msg AS (" +
                "    SELECT conversation_id, MAX(id) AS last_message_id" +
                "    FROM chat_message" +
                "    GROUP BY conversation_id" +
                "), unread AS (" +
                "    SELECT cm.conversation_id, COUNT(*) AS unread_count" +
                "    FROM chat_message_status cms" +
                "    JOIN chat_message cm ON cms.message_id = cm.id" +
                "    WHERE cms.user_id = :userId AND cms.read_at IS NULL" +
                "    GROUP BY cm.conversation_id" +
                ") " +
                "SELECT c.id, c.type, c.title, c.avatar_url, c.updated_at, " +
                "       lm.last_message_id, msg.sender_id AS last_message_sender_id, msg.message_type AS last_message_type, " +
                "       msg.content AS last_message_content, msg.created_at AS last_message_at, " +
                "       COALESCE(u.unread_count, 0) AS unread_count " +
                "FROM chat_conversation c " +
                "JOIN chat_conversation_member m ON c.id = m.conversation_id AND m.user_id = :userId " +
                "LEFT JOIN last_msg lm ON lm.conversation_id = c.id " +
                "LEFT JOIN chat_message msg ON msg.id = lm.last_message_id " +
                "LEFT JOIN unread u ON u.conversation_id = c.id " +
                "ORDER BY c.updated_at DESC";
        return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId), SUMMARY_MAPPER);
    }

    public Long create(ChatConversation conversation) {
        String sql = "INSERT INTO chat_conversation(type, title, avatar_url, created_by, created_at, updated_at) " +
                "VALUES (:type, :title, :avatarUrl, :createdBy, :createdAt, :updatedAt)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("type", conversation.getType())
                .addValue("title", conversation.getTitle())
                .addValue("avatarUrl", conversation.getAvatarUrl())
                .addValue("createdBy", conversation.getCreatedBy())
                .addValue("createdAt", Timestamp.from(conversation.getCreatedAt()))
                .addValue("updatedAt", Timestamp.from(conversation.getUpdatedAt()));
        jdbcTemplate.update(sql, params);
        return jdbcTemplate.getJdbcTemplate().queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public void touch(Long conversationId, Instant updatedAt) {
        jdbcTemplate.update("UPDATE chat_conversation SET updated_at = :updatedAt WHERE id = :id",
                new MapSqlParameterSource()
                        .addValue("id", conversationId)
                        .addValue("updatedAt", Timestamp.from(updatedAt)));
    }

    private static class ChatConversationRowMapper implements RowMapper<ChatConversation> {
        @Override
        public ChatConversation mapRow(ResultSet rs, int rowNum) throws SQLException {
            return ChatConversation.builder()
                    .id(rs.getLong("id"))
                    .type(rs.getString("type"))
                    .title(rs.getString("title"))
                    .avatarUrl(rs.getString("avatar_url"))
                    .createdBy(rs.getLong("created_by"))
                    .createdAt(rs.getTimestamp("created_at").toInstant())
                    .updatedAt(rs.getTimestamp("updated_at").toInstant())
                    .build();
        }
    }

    private static class ChatConversationSummaryRowMapper implements RowMapper<ChatConversationSummary> {
        @Override
        public ChatConversationSummary mapRow(ResultSet rs, int rowNum) throws SQLException {
            java.sql.Timestamp lastMessageAt = rs.getTimestamp("last_message_at");
            return ChatConversationSummary.builder()
                    .conversationId(rs.getLong("id"))
                    .type(rs.getString("type"))
                    .title(rs.getString("title"))
                    .avatarUrl(rs.getString("avatar_url"))
                    .updatedAt(rs.getTimestamp("updated_at").toInstant())
                    .lastMessageId(rs.getObject("last_message_id") != null ? rs.getLong("last_message_id") : null)
                    .lastMessageSenderId(rs.getObject("last_message_sender_id") != null ? rs.getLong("last_message_sender_id") : null)
                    .lastMessageType(rs.getString("last_message_type"))
                    .lastMessagePreview(rs.getString("last_message_content"))
                    .lastMessageAt(lastMessageAt != null ? lastMessageAt.toInstant() : null)
                    .unreadCount(rs.getInt("unread_count"))
                    .build();
        }
    }
}
