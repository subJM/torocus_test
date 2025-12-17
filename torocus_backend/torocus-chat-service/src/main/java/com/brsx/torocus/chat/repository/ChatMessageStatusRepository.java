package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatMessageStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.sql.Timestamp;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ChatMessageStatusRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void upsertStatuses(List<ChatMessageStatus> statuses) {
        String sql = "INSERT INTO chat_message_status(message_id, user_id, delivered_at, read_at) VALUES (:mid, :uid, :delivered, :read) " +
                "ON DUPLICATE KEY UPDATE delivered_at = COALESCE(:delivered, delivered_at), read_at = COALESCE(:read, read_at)";
        for (ChatMessageStatus status : statuses) {
            jdbcTemplate.update(sql, new MapSqlParameterSource()
                    .addValue("mid", status.getMessageId())
                    .addValue("uid", status.getUserId())
                    .addValue("delivered", status.getDeliveredAt() != null ? Timestamp.from(status.getDeliveredAt()) : null)
                    .addValue("read", status.getReadAt() != null ? Timestamp.from(status.getReadAt()) : null));
        }
    }

    public void markRead(Long messageId, Long userId, Instant readAt) {
        jdbcTemplate.update("UPDATE chat_message_status SET read_at = :readAt WHERE message_id = :mid AND user_id = :uid",
                new MapSqlParameterSource().addValue("readAt", readAt != null ? Timestamp.from(readAt) : null).addValue("mid", messageId).addValue("uid", userId));
    }

    public void markDeliveredForConversation(Long conversationId, Long userId, Long upToMessageId, Instant deliveredAt) {
        StringBuilder sql = new StringBuilder("UPDATE chat_message_status cms " +
                "JOIN chat_message cm ON cms.message_id = cm.id " +
                "SET cms.delivered_at = COALESCE(cms.delivered_at, :deliveredAt) " +
                "WHERE cms.user_id = :userId AND cm.conversation_id = :conversationId AND cms.delivered_at IS NULL");
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("deliveredAt", Timestamp.from(deliveredAt))
                .addValue("userId", userId)
                .addValue("conversationId", conversationId);
        if (upToMessageId != null) {
            sql.append(" AND cm.id <= :upToMessageId");
            params.addValue("upToMessageId", upToMessageId);
        }
        jdbcTemplate.update(sql.toString(), params);
    }

    public int countUnread(Long conversationId, Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chat_message_status cms " +
                        "JOIN chat_message cm ON cms.message_id = cm.id " +
                        "WHERE cm.conversation_id = :conversationId AND cms.user_id = :userId AND cms.read_at IS NULL",
                new MapSqlParameterSource().addValue("conversationId", conversationId).addValue("userId", userId),
                Integer.class);
        return count != null ? count : 0;
    }
}
