package com.demo.easyquery.config.datasource;

import java.lang.annotation.*;

/**
 * 数据源切换注解
 * 可用于类或方法上，指定使用的数据源
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataSource {

    /**
     * 数据源类型代码
     * 可选值: "pg" (PostgreSQL), "dm" (Dameng), "primary" (默认主数据源)
     */
    String value() default "primary";

    /**
     * 数据源类型（枚举形式）
     * 优先级高于 value
     */
    DataSourceType type() default DataSourceType.PRIMARY;
}
