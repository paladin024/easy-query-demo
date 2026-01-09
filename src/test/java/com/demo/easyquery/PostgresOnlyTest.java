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
 * PostgreSQL 单数据库测试
 * 用于在达梦数据库不可用时测试基本功能
 */
@Slf4j
@SpringBootTest(properties = {
        "spring.datasource.pg.jdbc-url=jdbc:postgresql://localhost:5432/ins_bus",
        "spring.datasource.pg.username=postgres",
        "spring.datasource.pg.password=postgres",
        "spring.datasource.pg.driver-class-name=org.postgresql.Driver"
})
@Import(DataSourceConfig.class)
public class PostgresOnlyTest {

    @Autowired
    @Qualifier("pgDataSource")
    private DataSource pgDataSource;

    private final StringBuilder report = new StringBuilder();

    @BeforeEach
    public void setup() {
        log.info("========================================");
        log.info("开始PostgreSQL数据库测试");
        log.info("========================================");

        report.setLength(0);
        report.append("# PostgreSQL 测试报告\n\n");
        report.append("生成时间: ").append(LocalDateTime.now()).append("\n\n");
    }

    @Test
    public void testPostgresUserTable() {
        log.info("\n========================================");
        log.info("开始测试用户表 (t_user)");
        log.info("========================================\n");

        report.append("## PostgreSQL 数据库测试\n\n");

        try {
            // 1. 创建表
            createTable(pgDataSource, "PostgreSQL");

            // 2. 查询并插入数据（如果为空）
            List<User> users = queryAndInsertIfEmpty(pgDataSource, "PostgreSQL");

            // 3. 生成报告
            generateReport(users);

            // 4. 打印报告
            log.info("\n========================================");
            log.info("测试报告:");
            log.info("========================================\n");
            log.info("\n{}\n", report.toString());

            // 5. 保存报告
            saveReportToFile();

            log.info("\n✅ 测试完成！");

        } catch (Exception e) {
            log.error("测试执行失败: {}", e.getMessage(), e);
            throw new RuntimeException("测试执行失败: " + e.getMessage());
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
            log.info("✅ {} 表创建成功", dbName);
        }
    }

    private List<User> queryUsers(DataSource dataSource) throws SQLException {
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

    private void insertUser(DataSource dataSource, User user) throws SQLException {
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

            pstmt.executeUpdate();
            log.info("✅ 插入用户: {}, 年龄: {}, 余额: {}",
                    user.getUsername(), user.getAge(), user.getBalance());
        }
    }

    private List<User> queryAndInsertIfEmpty(DataSource dataSource, String dbName) throws SQLException {
        log.info("查询 {} 数据库中的用户数据...", dbName);

        List<User> users = queryUsers(dataSource);

        if (users.isEmpty()) {
            log.info("{} 数据库中没有数据，开始插入测试数据...", dbName);

            List<User> testUsers = createTestUsers();
            for (User user : testUsers) {
                insertUser(dataSource, user);
            }

            users = queryUsers(dataSource);
            log.info("✅ {} 插入完成，当前共有 {} 条用户数据", dbName, users.size());
        } else {
            log.info("✅ {} 数据库中已有 {} 条用户数据", dbName, users.size());
            for (User user : users) {
                log.info("   - 用户: {}, 年龄: {}, 余额: {}",
                        user.getUsername(), user.getAge(), user.getBalance());
            }
        }

        return users;
    }

    private List<User> createTestUsers() {
        List<User> users = new ArrayList<>();

        User user1 = new User();
        user1.setId(UUID.randomUUID().toString());
        user1.setUsername("张三");
        user1.setEmail("zhangsan@example.com");
        user1.setAge(25);
        user1.setBalance(new BigDecimal("1000.00"));
        user1.setCreateTime(LocalDateTime.now());
        user1.setUpdateTime(LocalDateTime.now());
        users.add(user1);

        User user2 = new User();
        user2.setId(UUID.randomUUID().toString());
        user2.setUsername("李四");
        user2.setEmail("lisi@example.com");
        user2.setAge(30);
        user2.setBalance(new BigDecimal("2000.00"));
        user2.setCreateTime(LocalDateTime.now());
        user2.setUpdateTime(LocalDateTime.now());
        users.add(user2);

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

    private void generateReport(List<User> users) {
        report.append("### 数据统计\n\n");
        report.append("**总记录数**: ").append(users.size()).append("\n\n");

        report.append("### 数据详情\n\n");
        if (users.isEmpty()) {
            report.append("无数据\n\n");
        } else {
            report.append("| ID | 用户名 | 邮箱 | 年龄 | 余额 | 创建时间 |\n");
            report.append("|----|--------|------|------|------|----------|\n");
            for (User user : users) {
                report.append("| ").append(user.getId())
                        .append(" | ").append(user.getUsername())
                        .append(" | ").append(user.getEmail())
                        .append(" | ").append(user.getAge())
                        .append(" | ").append(user.getBalance())
                        .append(" | ").append(user.getCreateTime())
                        .append(" |\n");
            }
            report.append("\n");
        }

        // 计算总余额
        BigDecimal total = users.stream()
                .map(User::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.append("### 总余额\n\n");
        report.append("**总余额**: ").append(total).append("\n\n");

        // 结论
        report.append("### 结论\n\n");
        report.append("✅ **测试通过**: PostgreSQL 数据库功能正常！\n");
        report.append("- 数据库连接正常\n");
        report.append("- 表创建成功\n");
        report.append("- 数据插入成功\n");
        report.append("- 数据查询成功\n");
    }

    private void saveReportToFile() {
        String fileName = "target/postgresql-test-report-" +
                System.currentTimeMillis() + ".md";

        try {
            java.nio.file.Files.writeString(
                    java.nio.file.Paths.get(fileName),
                    report.toString()
            );
            log.info("✅ 报告已保存到: {}", fileName);
        } catch (Exception e) {
            log.error("❌ 保存报告失败: {}", e.getMessage(), e);
        }
    }
}
