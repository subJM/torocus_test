package com.brsx.torocus.chat.repository;

import com.brsx.torocus.chat.domain.ChatMediaAsset;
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
public class ChatMediaRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public Long insert(ChatMediaAsset asset) {
        String sql = "INSERT INTO chat_media_asset(uploader_id, conversation_id, message_id, media_type, file_name, content_type, size_bytes, storage_key, checksum_sha256, status, created_at, expires_at) " +
                "VALUES (:uploaderId, :conversationId, :messageId, :mediaType, :fileName, :contentType, :sizeBytes, :storageKey, :checksum, :status, :createdAt, :expiresAt)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("uploaderId", asset.getUploaderId())
                .addValue("conversationId", asset.getConversationId())
                .addValue("messageId", asset.getMessageId())
                .addValue("mediaType", asset.getMediaType())
                .addValue("fileName", asset.getFileName())
                .addValue("contentType", asset.getContentType())
                .addValue("sizeBytes", asset.getSizeBytes())
                .addValue("storageKey", asset.getStorageKey())
                .addValue("checksum", asset.getChecksumSha256())
                .addValue("status", asset.getStatus())
                .addValue("createdAt", Timestamp.from(asset.getCreatedAt()))
                .addValue("expiresAt", asset.getExpiresAt() != null ? Timestamp.from(asset.getExpiresAt()) : null);
        jdbcTemplate.update(sql, params);
        return jdbcTemplate.getJdbcTemplate().queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public void updateStatus(Long id, String status, Long messageId, String checksum) {
        String sql = "UPDATE chat_media_asset SET status = :status, message_id = :messageId, checksum_sha256 = COALESCE(:checksum, checksum_sha256) WHERE id = :id";
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("status", status)
                .addValue("messageId", messageId)
                .addValue("checksum", checksum)
                .addValue("id", id));
    }

    public Optional<ChatMediaAsset> findById(Long id) {
        String sql = "SELECT id, uploader_id, conversation_id, message_id, media_type, file_name, content_type, size_bytes, storage_key, checksum_sha256, status, created_at, expires_at " +
                "FROM chat_media_asset WHERE id = :id";
        List<ChatMediaAsset> results = jdbcTemplate.query(sql, new MapSqlParameterSource("id", id), new ChatMediaAssetRowMapper());
        return results.stream().findFirst();
    }

    private static class ChatMediaAssetRowMapper implements RowMapper<ChatMediaAsset> {
        @Override
        public ChatMediaAsset mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp expires = rs.getTimestamp("expires_at");
            return ChatMediaAsset.builder()
                    .id(rs.getLong("id"))
                    .uploaderId(rs.getLong("uploader_id"))
                    .conversationId(rs.getObject("conversation_id") != null ? rs.getLong("conversation_id") : null)
                    .messageId(rs.getObject("message_id") != null ? rs.getLong("message_id") : null)
                    .mediaType(rs.getString("media_type"))
                    .fileName(rs.getString("file_name"))
                    .contentType(rs.getString("content_type"))
                    .sizeBytes(rs.getObject("size_bytes") != null ? rs.getLong("size_bytes") : null)
                    .storageKey(rs.getString("storage_key"))
                    .checksumSha256(rs.getString("checksum_sha256"))
                    .status(rs.getString("status"))
                    .createdAt(rs.getTimestamp("created_at").toInstant())
                    .expiresAt(expires != null ? expires.toInstant() : null)
                    .build();
        }
    }
}
