package com.demo.easyquery.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * 双数据源配置
 */
@Configuration
public class DataSourceConfig {

    // ==================== PostgreSQL 数据源配置 (主数据源) ====================

    @Bean(name = "pgDataSource")
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.pg")
    public DataSource pgDataSource() {
        return DataSourceBuilder.create().build();
    }

    // ==================== 达梦数据库数据源配置 ====================

    @Bean(name = "dmDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.dm")
    public DataSource dmDataSource() {
        return DataSourceBuilder.create().build();
    }

    // ==================== JdbcTemplate 配置 ====================

    @Bean(name = "pgJdbcTemplate")
    @Primary
    public JdbcTemplate pgJdbcTemplate() {
        return new JdbcTemplate(pgDataSource());
    }

    @Bean(name = "dmJdbcTemplate")
    public JdbcTemplate dmJdbcTemplate() {
        return new JdbcTemplate(dmDataSource());
    }
}
