package com.demo.easyquery;

import com.demo.easyquery.config.DataSourceConfig;
import com.demo.easyquery.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 双数据库对比测试
 *
 * 功能：
 * 1. 对 PostgreSQL 和达梦数据库中的相同表进行查询
 * 2. 如果没有数据，自动插入数据后再查询
 * 3. 生成对比报告
 */
@Slf4j
@SpringBootTest(properties = {
        "spring.datasource.pg.jdbc-url=jdbc:postgresql://localhost:5432/ins_bus",
        "spring.datasource.pg.username=postgres",
        "spring.datasource.pg.password=postgres",
        "spring.datasource.pg.driver-class-name=org.postgresql.Driver",
        "spring.datasource.dm.jdbc-url=jdbc:dm://localhost:5236/ins_bus",
        "spring.datasource.dm.username=ins_bus",
        "spring.datasource.dm.password=insbus123456!",
        "spring.datasource.dm.driver-class-name=dm.jdbc.driver.DmDriver",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
@Import(DataSourceConfig.class)
public class DatabaseComparisonTest {

    @Autowired
    @Qualifier("pgDataSource")
    private DataSource pgDataSource;

    @Autowired
    @Qualifier("dmDataSource")
    private DataSource dmDataSource;

    private final StringBuilder comparisonReport = new StringBuilder();

    @BeforeEach
    public void setup() {
        log.info("========================================");
        log.info("开始初始化双数据库对比测试");
        log.info("========================================");

        // 初始化报告
        comparisonReport.setLength(0);
        comparisonReport.append("# 数据库对比报告\n\n");
        comparisonReport.append("生成时间: ").append(LocalDateTime.now()).append("\n\n");
        comparisonReport.append("## 数据库信息\n\n");
        comparisonReport.append("- **PostgreSQL**: localhost:5432/ins_bus\n");
        comparisonReport.append("- **达梦**: localhost:5236/ins_bus\n\n");
    }

    @Test
    public void testCompareUserTable() {
        log.info("\n========================================");
        log.info("开始对比用户表 (t_user)");
        log.info("========================================\n");

        comparisonReport.append("## 表对比: t_user\n\n");

        try {
            // 1. 创建表结构
            createTable(pgDataSource, "PostgreSQL");
            createTable(dmDataSource, "达梦");

            // 2. 查询 PostgreSQL 数据
            List<User> pgUsers = queryAndInsertIfEmpty(pgDataSource, "PostgreSQL");

            // 3. 查询达梦数据库数据
            List<User> dmUsers = queryAndInsertIfEmpty(dmDataSource, "达梦");

            // 4. 生成对比报告
            generateComparisonReport(pgUsers, dmUsers);

            // 5. 打印报告
            log.info("\n========================================");
            log.info("对比报告:");
            log.info("========================================\n");
            log.info("\n{}\n", comparisonReport.toString());

            // 6. 保存报告到文件
            saveReportToFile();

        } catch (Exception e) {
            log.error("测试执行失败: {}", e.getMessage(), e);
            fail("测试执行失败: " + e.getMessage());
        }
    }

    private void createTable(DataSource dataSource, String dbName) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS t_user (" +
                "id VARCHAR(255) PRIMARY KEY, " +
                "username VARCHAR(100), " +
                "email VARCHAR(200), " +
                "age INTEGER, " +
                "balance DECIMAL(10,2), " +
                "create_time TIMESTAMP, " +
                "update_time TIMESTAMP" +
                ")";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            log.info("{} 创建表: {}", dbName, sql);
            stmt.execute(sql);
            log.info("{} 表创建成功", dbName);
        }
    }

    private List<User> queryUsers(DataSource dataSource, String dbName) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, email, age, balance, create_time, update_time FROM t_user";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getString("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setAge(rs.getInt("age"));
                user.setBalance(rs.getBigDecimal("balance"));
                user.setCreateTime(rs.getTimestamp("create_time") != null ?
                        rs.getTimestamp("create_time").toLocalDateTime() : null);
                user.setUpdateTime(rs.getTimestamp("update_time") != null ?
                        rs.getTimestamp("update_time").toLocalDateTime() : null);
                users.add(user);
            }
        }

        return users;
    }

    private void insertUser(DataSource dataSource, String dbName, User user) throws SQLException {
        String sql = "INSERT INTO t_user (id, username, email, age, balance, create_time, update_time) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getId());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getEmail());
            pstmt.setInt(4, user.getAge());
            pstmt.setBigDecimal(5, user.getBalance());
            pstmt.setTimestamp(6, user.getCreateTime() != null ?
                    Timestamp.valueOf(user.getCreateTime()) : null);
            pstmt.setTimestamp(7, user.getUpdateTime() != null ?
                    Timestamp.valueOf(user.getUpdateTime()) : null);

            int count = pstmt.executeUpdate();
            log.info("{} 插入用户: {}, 年龄: {}, 余额: {}",
                    dbName, user.getUsername(), user.getAge(), user.getBalance());
        }
    }

    private List<User> queryAndInsertIfEmpty(DataSource dataSource, String dbName) throws SQLException {
        log.info("查询 {} 数据库中的用户数据...", dbName);

        List<User> users = queryUsers(dataSource, dbName);

        if (users.isEmpty()) {
            log.info("{} 数据库中没有数据，开始插入测试数据...", dbName);

            // 插入3条测试数据
            List<User> testUsers = createTestUsers();
            for (User user : testUsers) {
                insertUser(dataSource, dbName, user);
            }

            // 再次查询
            users = queryUsers(dataSource, dbName);
            log.info("{} 插入完成，当前共有 {} 条用户数据", dbName, users.size());
        } else {
            log.info("{} 数据库中已有 {} 条用户数据", dbName, users.size());
            for (User user : users) {
                log.info("{} - 用户: {}, 年龄: {}, 余额: {}",
                        dbName, user.getUsername(), user.getAge(), user.getBalance());
            }
        }

        return users;
    }

    private List<User> createTestUsers() {
        List<User> users = new ArrayList<>();

        // 用户1
        User user1 = new User();
        user1.setId(UUID.randomUUID().toString());
        user1.setUsername("张三");
        user1.setEmail("zhangsan@example.com");
        user1.setAge(25);
        user1.setBalance(new BigDecimal("1000.00"));
        user1.setCreateTime(LocalDateTime.now());
        user1.setUpdateTime(LocalDateTime.now());
        users.add(user1);

        // 用户2
        User user2 = new User();
        user2.setId(UUID.randomUUID().toString());
        user2.setUsername("李四");
        user2.setEmail("lisi@example.com");
        user2.setAge(30);
        user2.setBalance(new BigDecimal("2000.00"));
        user2.setCreateTime(LocalDateTime.now());
        user2.setUpdateTime(LocalDateTime.now());
        users.add(user2);

        // 用户3
        User user3 = new User();
        user3.setId(UUID.randomUUID().toString());
        user3.setUsername("王五");
        user3.setEmail("wangwu@example.com");
        user3.setAge(28);
        user3.setBalance(new BigDecimal("1500.00"));
        user3.setCreateTime(LocalDateTime.now());
        user3.setUpdateTime(LocalDateTime.now());
        users.add(user3);

        return users;
    }

    private void generateComparisonReport(List<User> pgUsers, List<User> dmUsers) {
        comparisonReport.append("### 数据统计\n\n");
        comparisonReport.append("| 数据库 | 记录数 | \n");
        comparisonReport.append("|--------|--------| \n");
        comparisonReport.append("| PostgreSQL | ").append(pgUsers.size()).append(" | \n");
        comparisonReport.append("| 达梦 | ").append(dmUsers.size()).append(" | \n\n");

        // PostgreSQL 数据详情
        comparisonReport.append("### PostgreSQL 数据详情\n\n");
        if (pgUsers.isEmpty()) {
            comparisonReport.append("无数据\n\n");
        } else {
            comparisonReport.append("| ID | 用户名 | 邮箱 | 年龄 | 余额 | 创建时间 | \n");
            comparisonReport.append("|----|--------|------|------|------|----------| \n");
            for (User user : pgUsers) {
                comparisonReport.append("| ").append(user.getId())
                        .append(" | ").append(user.getUsername())
                        .append(" | ").append(user.getEmail())
                        .append(" | ").append(user.getAge())
                        .append(" | ").append(user.getBalance())
                        .append(" | ").append(user.getCreateTime())
                        .append(" | \n");
            }
            comparisonReport.append("\n");
        }

        // 达梦数据库数据详情
        comparisonReport.append("### 达梦数据库数据详情\n\n");
        if (dmUsers.isEmpty()) {
            comparisonReport.append("无数据\n\n");
        } else {
            comparisonReport.append("| ID | 用户名 | 邮箱 | 年龄 | 余额 | 创建时间 | \n");
            comparisonReport.append("|----|--------|------|------|------|----------| \n");
            for (User user : dmUsers) {
                comparisonReport.append("| ").append(user.getId())
                        .append(" | ").append(user.getUsername())
                        .append(" | ").append(user.getEmail())
                        .append(" | ").append(user.getAge())
                        .append(" | ").append(user.getBalance())
                        .append(" | ").append(user.getCreateTime())
                        .append(" | \n");
            }
            comparisonReport.append("\n");
        }

        // 数据一致性分析
        comparisonReport.append("### 数据一致性分析\n\n");
        if (pgUsers.size() == dmUsers.size()) {
            comparisonReport.append("✅ **记录数一致**: 两个数据库都有 ").append(pgUsers.size()).append(" 条记录\n\n");
        } else {
            comparisonReport.append("❌ **记录数不一致**: PostgreSQL 有 ").append(pgUsers.size())
                    .append(" 条，达梦有 ").append(dmUsers.size()).append(" 条\n\n");
        }

        // 计算总余额
        BigDecimal pgTotal = pgUsers.stream()
                .map(User::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal dmTotal = dmUsers.stream()
                .map(User::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        comparisonReport.append("### 总余额对比\n\n");
        comparisonReport.append("| 数据库 | 总余额 | \n");
        comparisonReport.append("|--------|--------| \n");
        comparisonReport.append("| PostgreSQL | ").append(pgTotal).append(" | \n");
        comparisonReport.append("| 达梦 | ").append(dmTotal).append(" | \n\n");

        if (pgTotal.compareTo(dmTotal) == 0) {
            comparisonReport.append("✅ **总余额一致**\n\n");
        } else {
            BigDecimal diff = pgTotal.subtract(dmTotal).abs();
            comparisonReport.append("❌ **总余额不一致**: 差异为 ").append(diff).append("\n\n");
        }

        // 结论
        comparisonReport.append("### 结论\n\n");
        if (pgUsers.size() == dmUsers.size() && pgTotal.compareTo(dmTotal) == 0) {
            comparisonReport.append("✅ **测试通过**: 两个数据库的数据完全一致！\n");
        } else {
            comparisonReport.append("⚠️ **测试警告**: 两个数据库的数据存在差异，请检查！\n");
        }
    }

    private void saveReportToFile() {
        String fileName = "target/database-comparison-report-" +
                System.currentTimeMillis() + ".md";

        try {
            java.nio.file.Files.writeString(
                    java.nio.file.Paths.get(fileName),
                    comparisonReport.toString()
            );
            log.info("报告已保存到: {}", fileName);
        } catch (Exception e) {
            log.error("保存报告失败: {}", e.getMessage(), e);
        }
    }

    private void fail(String message) {
        throw new RuntimeException(message);
    }
}
