package com.demo.easyquery.config;

import com.demo.easyquery.config.datasource.DataSourceContextHolder;
import com.demo.easyquery.config.datasource.DataSourceType;
import com.demo.easyquery.config.datasource.DynamicDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 多数据源配置（支持动态切换）
 */
@Configuration
public class DataSourceConfig {

    // ==================== PostgreSQL 数据源配置 ====================

    @Bean(name = "pgDataSource")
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

    // ==================== 动态数据源配置 ====================

    /**
     * 动态数据源 - 根据上下文自动切换
     */
    @Bean(name = "dynamicDataSource")
    @Primary
    public DataSource dynamicDataSource() {
        DynamicDataSource dynamicDataSource = new DynamicDataSource();

        // 设置目标数据源
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put(DataSourceType.POSTGRESQL.getCode(), pgDataSource());
        targetDataSources.put(DataSourceType.DAMENG.getCode(), dmDataSource());
        targetDataSources.put(DataSourceType.PRIMARY.getCode(), pgDataSource());

        dynamicDataSource.setTargetDataSources(targetDataSources);
        dynamicDataSource.setDefaultTargetDataSource(pgDataSource());

        return dynamicDataSource;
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
