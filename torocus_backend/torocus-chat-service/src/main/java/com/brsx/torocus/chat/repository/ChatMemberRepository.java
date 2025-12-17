package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatConversationMember;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChatMemberRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final RowMapper<ChatConversationMember> MAPPER = new ChatConversationMemberRowMapper();

    public void addMember(ChatConversationMember member) {
        String sql = "INSERT INTO chat_conversation_member(conversation_id, user_id, role, joined_at, muted_until, last_read_message_id) " +
                "VALUES (:conversationId, :userId, :role, :joinedAt, :mutedUntil, :lastRead) " +
                "ON DUPLICATE KEY UPDATE role = VALUES(role), muted_until = VALUES(muted_until)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("conversationId", member.getConversationId())
                .addValue("userId", member.getUserId())
                .addValue("role", member.getRole())
                .addValue("joinedAt", member.getJoinedAt() != null ? Timestamp.from(member.getJoinedAt()) : null)
                .addValue("mutedUntil", member.getMutedUntil() != null ? Timestamp.from(member.getMutedUntil()) : null)
                .addValue("lastRead", member.getLastReadMessageId());
        jdbcTemplate.update(sql, params);
    }

    public void removeMember(Long conversationId, Long userId) {
        jdbcTemplate.update("DELETE FROM chat_conversation_member WHERE conversation_id = :cid AND user_id = :uid",
                new MapSqlParameterSource().addValue("cid", conversationId).addValue("uid", userId));
    }

    public List<ChatConversationMember> findMembers(Long conversationId) {
        return jdbcTemplate.query(
                "SELECT conversation_id, user_id, role, joined_at, muted_until, last_read_message_id " +
                        "FROM chat_conversation_member WHERE conversation_id = :id",
                new MapSqlParameterSource("id", conversationId), MAPPER
        );
    }

    public Optional<ChatConversationMember> findMembership(Long conversationId, Long userId) {
        List<ChatConversationMember> results = jdbcTemplate.query(
                "SELECT conversation_id, user_id, role, joined_at, muted_until, last_read_message_id " +
                        "FROM chat_conversation_member WHERE conversation_id = :cid AND user_id = :uid",
                new MapSqlParameterSource().addValue("cid", conversationId).addValue("uid", userId), MAPPER
        );
        return results.stream().findFirst();
    }

    public void updateLastRead(Long conversationId, Long userId, Long messageId) {
        String sql = "UPDATE chat_conversation_member SET last_read_message_id = :mid WHERE conversation_id = :cid AND user_id = :uid";
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("mid", messageId)
                .addValue("cid", conversationId)
                .addValue("uid", userId));
    }

    public boolean isMember(Long conversationId, Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chat_conversation_member WHERE conversation_id = :cid AND user_id = :uid",
                new MapSqlParameterSource().addValue("cid", conversationId).addValue("uid", userId), Integer.class
        );
        return count != null && count > 0;
    }

    private static class ChatConversationMemberRowMapper implements RowMapper<ChatConversationMember> {
        @Override
        public ChatConversationMember mapRow(ResultSet rs, int rowNum) throws SQLException {
            java.sql.Timestamp mutedTimestamp = rs.getTimestamp("muted_until");
            Object lastReadObj = rs.getObject("last_read_message_id");
            return ChatConversationMember.builder()
                    .conversationId(rs.getLong("conversation_id"))
                    .userId(rs.getLong("user_id"))
                    .role(rs.getString("role"))
                    .joinedAt(rs.getTimestamp("joined_at").toInstant())
                    .mutedUntil(mutedTimestamp != null ? mutedTimestamp.toInstant() : null)
                    .lastReadMessageId(lastReadObj != null ? rs.getLong("last_read_message_id") : null)
                    .build();
        }
    }
}
