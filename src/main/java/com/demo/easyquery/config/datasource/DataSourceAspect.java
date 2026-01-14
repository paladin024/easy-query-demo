package com.demo.easyquery.config.datasource;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 数据源切换 AOP 切面
 * 拦截 @DataSource 注解，动态切换数据源
 */
@Slf4j
@Aspect
@Component
@Order(1) // 确保在事务切面之前执行
public class DataSourceAspect {

    @Pointcut("@annotation(com.demo.easyquery.config.datasource.DataSource) || " +
            "@within(com.demo.easyquery.config.datasource.DataSource)")
    public void dataSourcePointCut() {
    }

    @Around("dataSourcePointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 获取方法上的 @DataSource 注解
        DataSource dataSource = method.getAnnotation(DataSource.class);

        // 如果方法上没有注解，尝试获取类上的注解
        if (dataSource == null) {
            dataSource = point.getTarget().getClass().getAnnotation(DataSource.class);
        }

        if (dataSource != null) {
            // 确定数据源类型（优先使用 type，否则使用 value）
            DataSourceType dataSourceType = dataSource.type();
            if (dataSourceType == DataSourceType.PRIMARY && !"primary".equals(dataSource.value())) {
                dataSourceType = DataSourceType.fromCode(dataSource.value());
            }

            String previousDataSource = DataSourceContextHolder.getDataSourceType().getCode();
            DataSourceContextHolder.setDataSourceType(dataSourceType);

            try {
                log.debug("切换数据源: {} -> {}, 方法: {}",
                        previousDataSource,
                        dataSourceType.getCode(),
                        method.getName());
                return point.proceed();
            } finally {
                // 恢复之前的数据源
                log.debug("恢复数据源: {} -> {}, 方法: {}",
                        dataSourceType.getCode(),
                        previousDataSource,
                        method.getName());
                DataSourceContextHolder.setDataSourceType(DataSourceType.fromCode(previousDataSource));
            }
        }

        return point.proceed();
    }
}
