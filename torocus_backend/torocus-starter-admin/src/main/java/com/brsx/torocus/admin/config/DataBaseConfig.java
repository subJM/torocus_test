package com.brsx.torocus.admin.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.sql.SQLException;

@Configuration
public class DataBaseConfig {

    @Autowired
    private Environment evn;

    @Bean
    public DruidDataSource dataSource() {

        DruidDataSource source = new DruidDataSource();
        ///System.out.println(Arrays.toString(evn.getActiveProfiles()));
        //System.out.println(evn.getProperty("server.port"));
        source.setDriverClassName(evn.getProperty("jdbc.driver"));
        source.setUrl(evn.getProperty("jdbc.url"));
        source.setUsername(evn.getProperty("jdbc.username"));
        source.setPassword(evn.getProperty("jdbc.password"));

        try {
            source.setFilters(evn.getProperty("jdbc.filters"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        source.setMaxActive(evn.getProperty("jdbc.maxActive", int.class));
        source.setInitialSize(evn.getProperty("jdbc.initialSize", int.class));
        source.setMaxWait(evn.getProperty("jdbc.maxWait", int.class));
        source.setMinIdle(evn.getProperty("jdbc.minIdle", int.class));
        source.setTimeBetweenEvictionRunsMillis(evn.getProperty("jdbc.timeBetweenEvictionRunsMillis", int.class));
        source.setMinEvictableIdleTimeMillis(evn.getProperty("jdbc.minEvictableIdleTimeMillis", int.class));
        source.setTestWhileIdle(evn.getProperty("jdbc.testWhileIdle", boolean.class));
        source.setTestOnBorrow(evn.getProperty("jdbc.testOnBorrow", boolean.class));
        source.setTestOnReturn(evn.getProperty("jdbc.testOnReturn", boolean.class));
        source.setPoolPreparedStatements(evn.getProperty("jdbc.poolPreparedStatements", boolean.class));
        source.setMaxOpenPreparedStatements(evn.getProperty("jdbc.maxOpenPreparedStatements", int.class));
        
        // 추가 최적화 설정
        source.setRemoveAbandoned(true);
        source.setRemoveAbandonedTimeout(1800); // 30분
        source.setLogAbandoned(false); // 성능을 위해 로그 비활성화
        
        // MySQL 연결 최적화 파라미터
        source.setConnectionProperties("useServerPrepStmts=true;cachePrepStmts=true;prepStmtCacheSize=250;prepStmtCacheSqlLimit=2048;rewriteBatchedStatements=true");

        return source;
    }

}
