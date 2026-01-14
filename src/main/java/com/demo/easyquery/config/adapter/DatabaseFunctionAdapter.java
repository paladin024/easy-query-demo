package com.demo.easyquery.config.adapter;

/**
 * 数据库函数适配器接口
 * 用于适配不同数据库的特定函数差异
 */
public interface DatabaseFunctionAdapter {

    /**
     * 获取数据库类型
     */
    DatabaseType getDatabaseType();

    /**
     * 字符串拼接函数
     * PostgreSQL: || 或 CONCAT()
     * Dameng: + 或 CONCAT()
     */
    String concat(String... fields);

    /**
     * 获取当前时间函数
     */
    String now();

    /**
     * 日期格式化函数
     */
    String dateFormat(String field, String format);

    /**
     * 日期加减函数
     */
    String dateAdd(String field, int days);

    /**
     * 字符串转小写
     */
    String lower(String field);

    /**
     * 字符串转大写
     */
    String upper(String field);

    /**
     * 字符串长度
     */
    String length(String field);

    /**
     * 字符串截取
     */
    String substring(String field, int start, int length);

    /**
     * 条件表达式 (CASE WHEN)
     */
    String caseWhen(String condition, String trueValue, String falseValue);

    /**
     * 空值处理
     * PostgreSQL: COALESCE()
     * Dameng: NVL() 或 COALESCE()
     */
    String coalesce(String field, String defaultValue);

    /**
     * 限制查询结果数量 (LIMIT)
     */
    String limit(int offset, int count);

    /**
     * 分页函数
     */
    String paginate(int page, int size);

    /**
     * 模糊查询 (LIKE)
     */
    String like(String field, String pattern);

    /**
     * 正则表达式匹配
     */
    String regexMatch(String field, String pattern);

    /**
     * 类型转换
     */
    String cast(String field, String targetType);

    /**
     * 聚合函数 - COUNT
     */
    String count(String field);

    /**
     * 聚合函数 - SUM
     */
    String sum(String field);

    /**
     * 聚合函数 - AVG
     */
    String avg(String field);

    /**
     * 聚合函数 - MAX
     */
    String max(String field);

    /**
     * 聚合函数 - MIN
     */
    String min(String field);
}
