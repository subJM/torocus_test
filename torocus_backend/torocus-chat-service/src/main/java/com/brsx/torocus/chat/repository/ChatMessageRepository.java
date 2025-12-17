package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatMessage;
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
public class ChatMessageRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<ChatMessage> MAPPER = new ChatMessageRowMapper();

    public Long insert(ChatMessage message) {
        String sql = "INSERT INTO chat_message(conversation_id, sender_id, message_type, content, media_uri, kafka_offset, client_message_id, created_at) " +
                "VALUES (:cid, :sid, :type, :content, :media, :offset, :clientId, :created)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("cid", message.getConversationId())
                .addValue("sid", message.getSenderId())
                .addValue("type", message.getMessageType())
                .addValue("content", message.getContent())
                .addValue("media", message.getMediaUri())
                .addValue("offset", message.getKafkaOffset())
                .addValue("clientId", message.getClientMessageId())
                .addValue("created", message.getCreatedAt() != null ? Timestamp.from(message.getCreatedAt()) : null);
        jdbcTemplate.update(sql, params);
        return jdbcTemplate.getJdbcTemplate().queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public List<ChatMessage> findByConversation(Long conversationId, Long cursor, int limit) {
        StringBuilder sql = new StringBuilder("SELECT id, conversation_id, sender_id, message_type, content, media_uri, kafka_offset, client_message_id, created_at " +
                "FROM chat_message WHERE conversation_id = :cid");
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("cid", conversationId).addValue("limit", limit);
        if (cursor != null) {
            sql.append(" AND id < :cursor");
            params.addValue("cursor", cursor);
        }
        sql.append(" ORDER BY id DESC LIMIT :limit");
        return jdbcTemplate.query(sql.toString(), params, MAPPER);
    }

    public List<ChatMessage> findSince(Long conversationId, Long afterId, int limit) {
        StringBuilder sql = new StringBuilder("SELECT id, conversation_id, sender_id, message_type, content, media_uri, kafka_offset, client_message_id, created_at " +
                "FROM chat_message WHERE conversation_id = :cid");
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("cid", conversationId).addValue("limit", limit);
        if (afterId != null) {
            sql.append(" AND id > :afterId");
            params.addValue("afterId", afterId);
        }
        sql.append(" ORDER BY id ASC LIMIT :limit");
        return jdbcTemplate.query(sql.toString(), params, MAPPER);
    }

    public Optional<ChatMessage> findById(Long messageId) {
        String sql = "SELECT id, conversation_id, sender_id, message_type, content, media_uri, kafka_offset, client_message_id, created_at " +
                "FROM chat_message WHERE id = :id";
        List<ChatMessage> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", messageId), MAPPER);
        return results.stream().findFirst();
    }

    public boolean existsByClientMessageId(String clientMessageId) {
        if (clientMessageId == null) {
            return false;
        }
        String sql = "SELECT 1 FROM chat_message WHERE client_message_id = :clientId LIMIT 1";
        List<Integer> results = jdbcTemplate.query(sql, new MapSqlParameterSource("clientId", clientMessageId), (rs, rowNum) -> 1);
        return !results.isEmpty();
    }

    private static class ChatMessageRowMapper implements RowMapper<ChatMessage> {
        @Override
        public ChatMessage mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp created = rs.getTimestamp("created_at");
            return ChatMessage.builder()
                    .id(rs.getLong("id"))
                    .conversationId(rs.getLong("conversation_id"))
                    .senderId(rs.getLong("sender_id"))
                    .messageType(rs.getString("message_type"))
                    .content(rs.getString("content"))
                    .mediaUri(rs.getString("media_uri"))
                    .kafkaOffset(rs.getLong("kafka_offset"))
                    .clientMessageId(rs.getString("client_message_id"))
                    .createdAt(created != null ? created.toInstant() : null)
                    .build();
        }
    }
}
