package com.demo.easyquery.config.adapter;

import lombok.Getter;

/**
 * PostgreSQL 数据库函数适配器实现
 */
@Getter
public class PostgreSQLFunctionAdapter implements DatabaseFunctionAdapter {

    private final DatabaseType databaseType = DatabaseType.POSTGRESQL;

    @Override
    public String concat(String... fields) {
        if (fields == null || fields.length == 0) {
            return "''";
        }
        if (fields.length == 1) {
            return fields[0];
        }
        // PostgreSQL 使用 || 操作符或 CONCAT 函数
        return String.join(" || ", fields);
    }

    @Override
    public String now() {
        return "NOW()";
    }

    @Override
    public String dateFormat(String field, String format) {
        // PostgreSQL 使用 TO_CHAR
        return String.format("TO_CHAR(%s, '%s')", field, convertDateFormat(format));
    }

    @Override
    public String dateAdd(String field, int days) {
        return String.format("%s + INTERVAL '%d days'", field, days);
    }

    @Override
    public String lower(String field) {
        return String.format("LOWER(%s)", field);
    }

    @Override
    public String upper(String field) {
        return String.format("UPPER(%s)", field);
    }

    @Override
    public String length(String field) {
        return String.format("LENGTH(%s)", field);
    }

    @Override
    public String substring(String field, int start, int length) {
        // PostgreSQL SUBSTRING 从 1 开始
        return String.format("SUBSTRING(%s FROM %d FOR %d)", field, start, length);
    }

    @Override
    public String caseWhen(String condition, String trueValue, String falseValue) {
        return String.format("CASE WHEN %s THEN %s ELSE %s END", condition, trueValue, falseValue);
    }

    @Override
    public String coalesce(String field, String defaultValue) {
        return String.format("COALESCE(%s, %s)", field, defaultValue);
    }

    @Override
    public String limit(int offset, int count) {
        return String.format("LIMIT %d OFFSET %d", count, offset);
    }

    @Override
    public String paginate(int page, int size) {
        int offset = (page - 1) * size;
        return String.format("LIMIT %d OFFSET %d", size, offset);
    }

    @Override
    public String like(String field, String pattern) {
        return String.format("%s LIKE '%s'", field, pattern);
    }

    @Override
    public String regexMatch(String field, String pattern) {
        // PostgreSQL 使用 ~ 操作符
        return String.format("%s ~ '%s'", field, pattern);
    }

    @Override
    public String cast(String field, String targetType) {
        return String.format("CAST(%s AS %s)", field, targetType);
    }

    @Override
    public String count(String field) {
        return "COUNT(" + field + ")";
    }

    @Override
    public String sum(String field) {
        return "SUM(" + field + ")";
    }

    @Override
    public String avg(String field) {
        return "AVG(" + field + ")";
    }

    @Override
    public String max(String field) {
        return "MAX(" + field + ")";
    }

    @Override
    public String min(String field) {
        return "MIN(" + field + ")";
    }

    /**
     * 转换日期格式
     * 将标准格式转换为 PostgreSQL 格式
     */
    private String convertDateFormat(String format) {
        // 简单的格式转换示例
        // YYYY-MM-DD -> YYYY-MM-DD
        return format.replace("yyyy", "YYYY")
                .replace("MM", "MM")
                .replace("dd", "DD")
                .replace("HH", "HH24")
                .replace("mm", "MI")
                .replace("ss", "SS");
    }
}
