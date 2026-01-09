package com.demo.easyquery;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 达梦数据库连接测试
 * 用于诊断连接问题
 */
@Slf4j
public class DamengConnectionTest {

    @Test
    public void testDamengConnection() {
        String url = "jdbc:dm://localhost:5236/ins_bus";
        String username = "ins_bus";
        String password = "insbus123456!";

        log.info("========================================");
        log.info("开始测试达梦数据库连接");
        log.info("========================================");
        log.info("URL: {}", url);
        log.info("Username: {}", username);
        log.info("========================================\n");

        try {
            // 1. 测试驱动是否加载
            log.info("1. 测试驱动加载...");
            Class.forName("dm.jdbc.driver.DmDriver");
            log.info("✅ 达梦驱动加载成功\n");

            // 2. 测试连接
            log.info("2. 尝试连接数据库...");
            Connection conn = DriverManager.getConnection(url, username, password);
            log.info("✅ 数据库连接成功！");
            log.info("   连接对象: {}", conn);
            log.info("   数据库产品名称: {}", conn.getMetaData().getDatabaseProductName());
            log.info("   数据库版本: {}", conn.getMetaData().getDatabaseProductVersion());
            log.info("");

            // 3. 测试简单查询
            log.info("3. 测试简单查询...");
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery("SELECT * FROM V$TABLES WHERE ROWNUM <= 5");
            log.info("✅ 查询执行成功！");
            log.info("   前5个表：");
            int count = 0;
            while (rs.next()) {
                count++;
                log.info("   {}. {}", count, rs.getString("TABLE_NAME"));
            }

            // 4. 关闭连接
            rs.close();
            stmt.close();
            conn.close();
            log.info("\n========================================");
            log.info("✅ 所有测试通过！达梦数据库连接正常！");
            log.info("========================================\n");

        } catch (ClassNotFoundException e) {
            log.error("❌ 驱动加载失败: {}", e.getMessage());
            log.error("   请确认达梦JDBC驱动已正确添加到pom.xml");
            log.error("   当前依赖: com.dameng:DmJdbcDriver18:8.1.2.192");
        } catch (SQLException e) {
            log.error("❌ 数据库连接失败: {}", e.getMessage());
            log.error("   SQLState: {}", e.getSQLState());
            log.error("   错误代码: {}", e.getErrorCode());

            // 分析常见错误
            if (e.getMessage().contains("Connect refused") || e.getMessage().contains("Connection refused")) {
                log.error("");
                log.error("【诊断】连接被拒绝，可能的原因：");
                log.error("   1. 达梦数据库服务未启动");
                log.error("   2. 端口号错误（当前: 5236）");
                log.error("   3. 防火墙阻止了连接");
                log.error("");
                log.error("【解决方案】");
                log.error("   1. 检查达梦服务状态:");
                log.error("      ps aux | grep dm");
                log.error("   2. 检查端口是否监听:");
                log.error("      netstat -an | grep 5236");
                log.error("      或: lsof -i :5236");
            } else if (e.getMessage().contains("网络通信异常") || e.getMessage().contains("Can't assign requested address")) {
                log.error("");
                log.error("【诊断】网络通信异常");
                log.error("   可能的原因：");
                log.error("   1. 数据库服务未启动");
                log.error("   2. 监听器未配置或未启动");
                log.error("   3. IP地址或端口号错误");
                log.error("");
                log.error("【解决方案】");
                log.error("   1. 检查达梦数据库是否启动:");
                log.error("      - Linux: systemctl status DmService*");
                log.error("      - 或: ./DmService... status");
                log.error("   2. 检查dm.ini中的PORT_NO是否为5236");
                log.error("   3. 使用disql测试连接:");
                log.error("      ./disql ins_bus/insbus123456!");
            } else if (e.getMessage().contains("用户") || e.getMessage().contains("密码") || e.getMessage().contains("login")) {
                log.error("");
                log.error("【诊断】用户名或密码错误");
                log.error("   可能的原因：");
                log.error("   1. 用户名不存在");
                log.error("   2. 密码错误");
                log.error("   3. 用户被锁定或禁用");
                log.error("");
                log.error("【解决方案】");
                log.error("   1. 使用disql验证用户名密码:");
                log.error("      ./disql ins_bus/insbus123456!");
                log.error("   2. 检查用户状态:");
                log.error("      SELECT * FROM DBA_USERS WHERE USERNAME='INS_BUS';");
            } else if (e.getMessage().contains("数据库") || e.getMessage().contains("不存在")) {
                log.error("");
                log.error("【诊断】数据库不存在");
                log.error("   可能的原因：");
                log.error("   1. 数据库名称错误（当前: ins_bus）");
                log.error("");
                log.error("【解决方案】");
                log.error("   1. 查看所有数据库:");
                log.error("      ./disql SYSDBA/SYSDBA");
                log.error("      SELECT * FROM V$DATABASE;");
            }
        }
    }
}
