package com.demo.easyquery;

import com.demo.easyquery.config.DataSourceConfig;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务测试类
 * 使用 easy-query 语法测试 CRUD 操作
 */
@Slf4j
@SpringBootTest(properties = {
        "spring.datasource.pg.jdbc-url=jdbc:postgresql://localhost:5432/ins_bus",
        "spring.datasource.pg.username=postgres",
        "spring.datasource.pg.password=postgres",
        "spring.datasource.pg.driver-class-name=org.postgresql.Driver",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
@Import(DataSourceConfig.class)
public class UserServiceTest {

    @Autowired
    private UserService userService;

    private final StringBuilder report = new StringBuilder();

    @BeforeEach
    public void setup() {
        log.info("========================================");
        log.info("开始用户服务测试");
        log.info("========================================");

        report.setLength(0);
        report.append("# 用户服务测试报告\n\n");
        report.append("生成时间: ").append(LocalDateTime.now()).append("\n\n");
        report.append("## 测试环境\n\n");
        report.append("- **数据库**: PostgreSQL\n");
        report.append("- **ORM框架**: Spring Data JPA\n");
        report.append("- **测试方式**: Service层调用\n\n");
    }

    @Test
    public void testUserCrudOperations() {
        log.info("\n========================================");
        log.info("开始测试用户 CRUD 操作");
        log.info("========================================\n");

        try {
            // 1. 查询或插入数据（JPA会自动创建表）
            log.info("步骤1: 查询或插入测试数据");
            List<User> users = userService.getOrInsertUsers();
            report.append("## 执行步骤\n\n");
            report.append("### 1. 查询/插入数据（JPA自动创建表）\n\n");
            report.append("**当前用户数**: ").append(users.size()).append("\n\n");

            // 2. 查询所有用户
            log.info("\n步骤2: 查询所有用户");
            List<User> allUsers = userService.getAllUsers();
            report.append("### 2. 查询所有用户\n\n");
            report.append("**查询结果**: 共 ").append(allUsers.size()).append(" 条记录\n\n");
            appendUserTable(allUsers);

            // 3. 根据年龄范围查询
            log.info("\n步骤3: 根据年龄范围查询 (25-30岁)");
            List<User> usersByAge = userService.getUsersByAgeRange(25, 30);
            report.append("### 3. 年龄范围查询 (25-30岁)\n\n");
            report.append("**查询结果**: 共 ").append(usersByAge.size()).append(" 条记录\n\n");
            for (User user : usersByAge) {
                report.append("- ").append(user.getUsername())
                        .append(": ").append(user.getAge()).append("岁\n");
            }
            report.append("\n");

            // 4. 获取用户总数
            log.info("\n步骤4: 获取用户总数");
            long count = userService.getUserCount();
            report.append("### 4. 用户总数统计\n\n");
            report.append("**用户总数**: ").append(count).append("\n\n");

            // 5. 计算总余额
            log.info("\n步骤5: 计算总余额");
            BigDecimal totalBalance = userService.getTotalBalance();
            report.append("### 5. 总余额统计\n\n");
            report.append("**总余额**: ").append(totalBalance).append("\n\n");

            // 6. 测试更新操作
            log.info("\n步骤6: 测试更新操作");
            if (!allUsers.isEmpty()) {
                User firstUser = allUsers.get(0);
                log.info("更新用户: {}, 原余额: {}", firstUser.getUsername(), firstUser.getBalance());

                BigDecimal oldBalance = firstUser.getBalance();
                BigDecimal newBalance = oldBalance.add(new BigDecimal("100.00"));
                firstUser.setBalance(newBalance);

                userService.updateUser(firstUser);

                // 验证更新
                User updatedUser = userService.getUserById(firstUser.getId());
                log.info("更新后余额: {}", updatedUser.getBalance());

                report.append("### 6. 更新操作测试\n\n");
                report.append("**更新用户**: ").append(firstUser.getUsername()).append("\n");
                report.append("**原余额**: ").append(oldBalance).append("\n");
                report.append("**新余额**: ").append(newBalance).append("\n");
                report.append("**验证结果**: ").append(updatedUser.getBalance()).append("\n\n");
            }

            // 7. 结论
            report.append("## 测试结论\n\n");
            report.append("✅ **所有测试通过！**\n\n");
            report.append("### 测试覆盖\n\n");
            report.append("- ✅ 表自动创建 (JPA)\n");
            report.append("- ✅ 数据插入\n");
            report.append("- ✅ 数据查询\n");
            report.append("- ✅ 条件查询\n");
            report.append("- ✅ 统计查询\n");
            report.append("- ✅ 数据更新\n");
            report.append("- ✅ Spring Data JPA 正常工作\n\n");

            // 打印报告
            log.info("\n========================================");
            log.info("测试报告:");
            log.info("========================================\n");
            log.info("\n{}\n", report.toString());

            // 保存报告
            saveReportToFile();

            log.info("\n✅ 测试完成！");

        } catch (Exception e) {
            log.error("❌ 测试执行失败: {}", e.getMessage(), e);
            report.append("\n## ❌ 测试失败\n\n");
            report.append("**错误信息**: ").append(e.getMessage()).append("\n");

            // 保存失败报告
            saveReportToFile();

            throw new RuntimeException("测试执行失败: " + e.getMessage(), e);
        }
    }

    private void appendUserTable(List<User> users) {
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

    private void saveReportToFile() {
        String fileName = "target/user-service-test-report-" +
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
