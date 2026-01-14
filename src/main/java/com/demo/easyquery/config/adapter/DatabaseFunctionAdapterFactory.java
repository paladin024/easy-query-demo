package com.demo.easyquery.config.adapter;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据库函数适配器工厂
 * 根据数据库类型提供对应的函数适配器
 */
@Component
public class DatabaseFunctionAdapterFactory {

    private final Map<DatabaseType, DatabaseFunctionAdapter> adapterMap = new ConcurrentHashMap<>();

    public DatabaseFunctionAdapterFactory() {
        // 注册适配器
        adapterMap.put(DatabaseType.POSTGRESQL, new PostgreSQLFunctionAdapter());
        adapterMap.put(DatabaseType.DAMENG, new DamengFunctionAdapter());
    }

    /**
     * 根据数据库类型获取适配器
     */
    public DatabaseFunctionAdapter getAdapter(DatabaseType databaseType) {
        DatabaseFunctionAdapter adapter = adapterMap.get(databaseType);
        if (adapter == null) {
            throw new IllegalArgumentException("Unsupported database type: " + databaseType);
        }
        return adapter;
    }

    /**
     * 根据 JDBC URL 获取适配器
     */
    public DatabaseFunctionAdapter getAdapterByUrl(String jdbcUrl) {
        DatabaseType databaseType = DatabaseType.fromJdbcUrl(jdbcUrl);
        return getAdapter(databaseType);
    }

    /**
     * 获取 PostgreSQL 适配器
     */
    public DatabaseFunctionAdapter getPostgreSQLAdapter() {
        return getAdapter(DatabaseType.POSTGRESQL);
    }

    /**
     * 获取达梦数据库适配器
     */
    public DatabaseFunctionAdapter getDamengAdapter() {
        return getAdapter(DatabaseType.DAMENG);
    }
}
