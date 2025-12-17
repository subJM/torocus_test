package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatUserBlock;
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
public class ChatBlockRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void block(Long blockerId, Long blockedId) {
        String sql = "INSERT INTO chat_user_block(blocker_id, blocked_id, created_at) VALUES (:blocker, :blocked, :createdAt) " +
                "ON DUPLICATE KEY UPDATE created_at = VALUES(created_at)";
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("blocker", blockerId)
                .addValue("blocked", blockedId)
                .addValue("createdAt", Timestamp.from(Instant.now())));
    }

    public void unblock(Long blockerId, Long blockedId) {
        jdbcTemplate.update("DELETE FROM chat_user_block WHERE blocker_id = :blocker AND blocked_id = :blocked",
                new MapSqlParameterSource().addValue("blocker", blockerId).addValue("blocked", blockedId));
    }

    public boolean isBlocked(Long blockerId, Long blockedId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chat_user_block WHERE blocker_id = :blocker AND blocked_id = :blocked",
                new MapSqlParameterSource().addValue("blocker", blockerId).addValue("blocked", blockedId), Integer.class);
        return count != null && count > 0;
    }

    public boolean isBlockedBetween(Long userA, Long userB) {
        return isBlocked(userA, userB) || isBlocked(userB, userA);
    }

    public List<ChatUserBlock> findBlockedUsers(Long blockerId) {
        String sql = "SELECT blocker_id, blocked_id, created_at FROM chat_user_block WHERE blocker_id = :blocker";
        return jdbcTemplate.query(sql, new MapSqlParameterSource("blocker", blockerId), new ChatUserBlockRowMapper());
    }

    private static class ChatUserBlockRowMapper implements RowMapper<ChatUserBlock> {
        @Override
        public ChatUserBlock mapRow(ResultSet rs, int rowNum) throws SQLException {
            return ChatUserBlock.builder()
                    .blockerId(rs.getLong("blocker_id"))
                    .blockedId(rs.getLong("blocked_id"))
                    .createdAt(rs.getTimestamp("created_at").toInstant())
                    .build();
        }
    }
}
