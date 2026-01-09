package com.demo.easyquery.config;

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Easy-Query 配置类
 * 配置双数据源的 Easy-Query 客户端
 */
@Configuration
@RequiredArgsConstructor
public class EasyQueryConfig {

    private final DataSourceConfig dataSourceConfig;

    /**
     * PostgreSQL Easy-Query 客户端
     */
    @Bean(name = "pgEasyEntityQuery")
    @Primary
    public EasyEntityQuery pgEasyEntityQuery() {
        return new DefaultEasyEntityQuery(EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSourceConfig.pgDataSource())
                .optionConfigure(opt -> {
                    opt.setPrintSql(true);
                })
                .build());
    }

    /**
     * 达梦数据库 Easy-Query 客户端
     */
    @Bean(name = "dmEasyEntityQuery")
    public EasyEntityQuery dmEasyEntityQuery() {
        return new DefaultEasyEntityQuery(EasyQueryBootstrapper.defaultBuilderConfiguration()
                .setDefaultDataSource(dataSourceConfig.dmDataSource())
                .optionConfigure(opt -> {
                    opt.setPrintSql(true);
                })
                .build());
    }
}
