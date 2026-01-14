package com.demo.easyquery.config.adapter;

/**
 * 数据库类型枚举
 */
public enum DatabaseType {
    /**
     * PostgreSQL
     */
    POSTGRESQL("PostgreSQL", "org.postgresql.Driver"),

    /**
     * 达梦数据库
     */
    DAMENG("Dameng", "dm.jdbc.driver.DmDriver"),

    /**
     * 未知类型
     */
    UNKNOWN("Unknown", "");

    private final String displayName;
    private final String driverClassName;

    DatabaseType(String displayName, String driverClassName) {
        this.displayName = displayName;
        this.driverClassName = driverClassName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDriverClassName() {
        return driverClassName;
    }

    /**
     * 根据 JDBC URL 判断数据库类型
     */
    public static DatabaseType fromJdbcUrl(String jdbcUrl) {
        if (jdbcUrl == null) {
            return UNKNOWN;
        }
        if (jdbcUrl.contains("postgresql")) {
            return POSTGRESQL;
        } else if (jdbcUrl.contains("dm:")) {
            return DAMENG;
        }
        return UNKNOWN;
    }
}
