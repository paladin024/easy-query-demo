package com.demo.easyquery.config.datasource;

/**
 * 数据源类型枚举
 */
public enum DataSourceType {
    /**
     * PostgreSQL 数据源
     */
    POSTGRESQL("pg", "PostgreSQL"),

    /**
     * 达梦数据库数据源
     */
    DAMENG("dm", "Dameng"),

    /**
     * 主数据源 (默认 PostgreSQL)
     */
    PRIMARY("primary", "Primary");

    private final String code;
    private final String description;

    DataSourceType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取数据源类型
     */
    public static DataSourceType fromCode(String code) {
        for (DataSourceType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return PRIMARY;
    }
}
