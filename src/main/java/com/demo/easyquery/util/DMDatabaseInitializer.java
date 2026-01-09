package com.demo.easyquery.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 达梦数据库初始化器
 * 应用启动时自动创建表和插入测试数据
 */
@Slf4j
@Component
public class DMDatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate dmJdbcTemplate;

    public DMDatabaseInitializer(@Qualifier("dmJdbcTemplate") JdbcTemplate dmJdbcTemplate) {
        this.dmJdbcTemplate = dmJdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // 检查表是否已存在
            Integer count = dmJdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM USER_TABLES WHERE TABLE_NAME = 'T_PRODUCT'",
                Integer.class
            );

            if (count != null && count > 0) {
                log.info("达梦数据库 T_PRODUCT 表已存在，跳过初始化");
                return;
            }

            log.info("开始初始化达梦数据库...");

            // 创建表
            String createTableSql = """
                CREATE TABLE T_PRODUCT (
                    ID VARCHAR(50) PRIMARY KEY,
                    NAME VARCHAR(100) NOT NULL,
                    DESCRIPTION VARCHAR(500),
                    PRICE DECIMAL(10,2) NOT NULL,
                    STOCK INTEGER NOT NULL,
                    CREATE_TIME TIMESTAMP NOT NULL,
                    UPDATE_TIME TIMESTAMP NOT NULL
                )
                """;
            dmJdbcTemplate.execute(createTableSql);
            log.info("T_PRODUCT 表创建成功");

            // 插入测试数据
            String[] insertSqls = {
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('1', '笔记本电脑', '高性能商务笔记本，16GB内存，512GB固态硬盘', 5999.00, 50, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('2', '无线鼠标', '人体工学设计，2.4G无线连接', 89.00, 200, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('3', '机械键盘', '青轴机械键盘，RGB背光', 299.00, 100, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('4', '显示器', '27英寸4K高清显示器，IPS面板', 2499.00, 30, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('5', '耳机', '降噪蓝牙耳机，30小时续航', 399.00, 80, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('6', 'U盘', '128GB USB3.0高速U盘', 79.00, 500, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('7', '移动硬盘', '2TB移动硬盘，USB3.1接口', 499.00, 60, SYSDATE, SYSDATE)",
                "INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES ('8', '路由器', '千兆双频路由器，WiFi6', 199.00, 150, SYSDATE, SYSDATE)"
            };

            for (String sql : insertSqls) {
                dmJdbcTemplate.execute(sql);
            }

            log.info("达梦数据库初始化完成，插入了 8 条产品数据");

        } catch (Exception e) {
            log.warn("达梦数据库初始化失败（可能是表已存在或连接问题）: {}", e.getMessage());
            // 不抛出异常，避免影响应用启动
        }
    }
}
