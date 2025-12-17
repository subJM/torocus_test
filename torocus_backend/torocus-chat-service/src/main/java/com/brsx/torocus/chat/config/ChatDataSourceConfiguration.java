package com.brsx.torocus.chat.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class ChatDataSourceConfiguration {

    @Value("${chat.datasource.url}")
    private String jdbcUrl;

    @Value("${chat.datasource.username}")
    private String username;

    @Value("${chat.datasource.password}")
    private String password;

    @Value("${chat.datasource.pool-size:10}")
    private int poolSize;

    @Bean
    public DataSource chatDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(20); // 10 → 20
        config.setMinimumIdle(5); // 최소 유지 연결
        config.setConnectionTimeout(30000); // 연결 타임아웃 (30초)
        config.setIdleTimeout(600000); // 유휴 타임아웃 (10분)
        config.setMaxLifetime(1800000); // 최대 생명주기 (30분)
        config.setLeakDetectionThreshold(60000); // 연결 누수 감지 (60초)
        config.setPoolName("torocus-chat-hikari");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("rewriteBatchedStatements", "true");
        return new HikariDataSource(config);
    }

    @Bean
    public NamedParameterJdbcTemplate chatJdbcTemplate(DataSource chatDataSource) {
        return new NamedParameterJdbcTemplate(chatDataSource);
    }
}
