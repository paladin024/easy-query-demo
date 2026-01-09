package com.demo.easyquery.service;

import com.demo.easyquery.entity.User;
import com.demo.easyquery.repository.pg.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 用户服务层 - 处理业务逻辑
 */
@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 创建新用户
     */
    public User createUser(String username, String email, Integer age, BigDecimal balance) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setEmail(email);
        user.setAge(age);
        user.setBalance(balance);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        User savedUser = userRepository.save(user);
        log.info("✅ 创建用户成功: {}", username);
        return savedUser;
    }

    /**
     * 批量创建测试用户
     */
    public void createTestUsers() {
        log.info("开始创建测试用户...");

        List<User> testUsers = List.of(
                createTestUser("张三", "zhangsan@example.com", 25, new BigDecimal("1000.00")),
                createTestUser("李四", "lisi@example.com", 30, new BigDecimal("2000.00")),
                createTestUser("王五", "wangwu@example.com", 28, new BigDecimal("1500.00"))
        );

        userRepository.saveAll(testUsers);
        log.info("✅ 测试用户创建完成，共 {} 个", testUsers.size());
    }

    /**
     * 创建测试用户辅助方法
     */
    private User createTestUser(String username, String email, Integer age, BigDecimal balance) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setEmail(email);
        user.setAge(age);
        user.setBalance(balance);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        return user;
    }

    /**
     * 根据ID查询用户
     */
    public User getUserById(String id) {
        return userRepository.findById(id);
    }

    /**
     * 查询所有用户
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 根据用户名查询
     */
    public List<User> getUsersByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 根据年龄范围查询用户
     */
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * 更新用户信息
     */
    public User updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        log.info("✅ 更新用户成功: {}", user.getUsername());
        return savedUser;
    }

    /**
     * 删除用户
     */
    public void deleteUser(String id) {
        userRepository.deleteById(id);
        log.info("✅ 删除用户成功，ID: {}", id);
    }

    /**
     * 获取用户总数
     */
    public long getUserCount() {
        return userRepository.count();
    }

    /**
     * 计算所有用户的总余额
     */
    public BigDecimal getTotalBalance() {
        return userRepository.sumBalance();
    }

    /**
     * 如果没有数据则插入测试数据
     */
    public List<User> getOrInsertUsers() {
        List<User> users = userRepository.findAll();

        if (users.isEmpty()) {
            log.info("数据库中没有数据，开始插入测试数据...");
            createTestUsers();
            users = userRepository.findAll();
            log.info("✅ 数据插入完成，当前共有 {} 条用户数据", users.size());
        } else {
            log.info("✅ 数据库中已有 {} 条用户数据", users.size());
            for (User user : users) {
                log.info("   - 用户: {}, 年龄: {}, 余额: {}",
                        user.getUsername(), user.getAge(), user.getBalance());
            }
        }

        return users;
    }
}
