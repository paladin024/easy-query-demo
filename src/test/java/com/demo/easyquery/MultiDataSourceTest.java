package com.demo.easyquery;

import com.demo.easyquery.entity.Product;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import com.demo.easyquery.service.MultiDataSourceService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多数据源查询测试
 * 测试 PostgreSQL 和 达梦数据库的同时查询功能
 */
@Slf4j
@SpringBootTest
class MultiDataSourceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private MultiDataSourceService multiDataSourceService;

    @BeforeEach
    void setUp() {
        // JPA会自动创建表（hibernate.hbm2ddl.auto=update）
        log.info("测试初始化完成");
    }

    @Test
    void testInsertAndQueryUser() {
        // 创建测试用户
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername("test_user");
        user.setEmail("test@example.com");
        user.setAge(25);
        user.setBalance(new BigDecimal("1000.00"));
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 插入用户
        userRepository.save(user);
        log.info("用户插入成功: {}", user.getUsername());

        // 查询用户
        User foundUser = userRepository.findById(user.getId());
        assertNotNull(foundUser);
        assertEquals("test_user", foundUser.getUsername());
        assertEquals("test@example.com", foundUser.getEmail());
        assertEquals(25, foundUser.getAge());
        assertEquals(0, new BigDecimal("1000.00").compareTo(foundUser.getBalance()));

        log.info("用户查询成功: {}", foundUser);
    }

    @Test
    void testInsertAndQueryProduct() {
        // 创建测试产品
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName("测试产品");
        product.setDescription("这是一个测试产品");
        product.setPrice(new BigDecimal("99.99"));
        product.setStock(100);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());

        // 插入产品
        productRepository.save(product);
        log.info("产品插入成功: {}", product.getName());

        // 查询产品
        Product foundProduct = productRepository.findById(product.getId());
        assertNotNull(foundProduct);
        assertEquals("测试产品", foundProduct.getName());
        assertEquals("这是一个测试产品", foundProduct.getDescription());
        assertEquals(0, new BigDecimal("99.99").compareTo(foundProduct.getPrice()));
        assertEquals(100, foundProduct.getStock());

        log.info("产品查询成功: {}", foundProduct);
    }

    @Test
    void testBatchInsertUsers() {
        // 批量创建用户
        List<User> users = List.of(
                createUser("user1", "user1@example.com", 20, new BigDecimal("500.00")),
                createUser("user2", "user2@example.com", 25, new BigDecimal("1000.00")),
                createUser("user3", "user3@example.com", 30, new BigDecimal("1500.00"))
        );

        userRepository.saveAll(users);
        log.info("批量插入用户成功，数量: {}", users.size());

        // 查询所有用户
        List<User> allUsers = userRepository.findAll();
        assertTrue(allUsers.size() >= 3);
        log.info("当前用户总数: {}", allUsers.size());
    }

    @Test
    void testBatchInsertProducts() {
        // 批量创建产品
        List<Product> products = List.of(
                createProduct("产品A", "产品A描述", new BigDecimal("10.00"), 50),
                createProduct("产品B", "产品B描述", new BigDecimal("20.00"), 100),
                createProduct("产品C", "产品C描述", new BigDecimal("30.00"), 150)
        );

        productRepository.saveAll(products);
        log.info("批量插入产品成功，数量: {}", products.size());

        // 查询所有产品
        List<Product> allProducts = productRepository.findAll();
        assertTrue(allProducts.size() >= 3);
        log.info("当前产品总数: {}", allProducts.size());
    }

    @Test
    void testQueryBothDatabasesParallel() {
        // 准备测试数据
        User user = createUser("parallel_test", "parallel@example.com", 28, new BigDecimal("800.00"));
        Product product = createProduct("并行测试产品", "并行测试", new BigDecimal("88.88"), 88);

        userRepository.save(user);
        productRepository.save(product);

        // 并行查询两个数据库
        Map<String, Object> result = multiDataSourceService.queryBothDatabases();

        assertNotNull(result);
        assertTrue(result.containsKey("pgUsers"));
        assertTrue(result.containsKey("dmProducts"));
        assertTrue(result.containsKey("pgUserCount"));
        assertTrue(result.containsKey("dmProductCount"));

        log.info("并行查询结果: PostgreSQL 用户数={}, 达梦产品数={}",
                result.get("pgUserCount"), result.get("dmProductCount"));
    }

    @Test
    void testQueryStatistics() {
        // 准备测试数据
        userRepository.saveAll(List.of(
                createUser("stat1", "stat1@example.com", 20, new BigDecimal("100.00")),
                createUser("stat2", "stat2@example.com", 30, new BigDecimal("200.00"))
        ));

        productRepository.saveAll(List.of(
                createProduct("统计产品A", "描述A", new BigDecimal("50.00"), 10),
                createProduct("统计产品B", "描述B", new BigDecimal("100.00"), 20)
        ));

        // 查询统计信息
        Map<String, Object> stats = multiDataSourceService.queryStatistics();

        assertNotNull(stats);
        assertTrue(stats.containsKey("postgresql"));
        assertTrue(stats.containsKey("dameng"));

        log.info("统计查询结果: {}", stats);
    }

    @Test
    void testQueryByCondition() {
        // 准备测试数据
        userRepository.saveAll(List.of(
                createUser("条件测试1", "cond1@example.com", 20, new BigDecimal("100.00")),
                createUser("条件测试2", "cond2@example.com", 30, new BigDecimal("200.00"))
        ));

        productRepository.saveAll(List.of(
                createProduct("条件产品A", "描述A", new BigDecimal("50.00"), 10),
                createProduct("条件产品B", "描述B", new BigDecimal("150.00"), 20)
        ));

        // 根据条件查询
        Map<String, Object> result = multiDataSourceService.queryByCondition("条件测试1", null, null);

        assertNotNull(result);
        assertTrue(result.containsKey("users"));
        assertTrue(result.containsKey("products"));

        List<User> users = (List<User>) result.get("users");
        assertTrue(users.size() >= 1);

        log.info("条件查询结果: 用户数={}", users.size());
    }

    @Test
    void testFindByAgeRange() {
        // 准备测试数据
        userRepository.saveAll(List.of(
                createUser("age20", "age20@example.com", 20, new BigDecimal("100.00")),
                createUser("age25", "age25@example.com", 25, new BigDecimal("200.00")),
                createUser("age30", "age30@example.com", 30, new BigDecimal("300.00"))
        ));

        // 查询年龄在 22-28 之间的用户
        List<User> users = userRepository.findByAgeBetween(22, 28);

        assertTrue(users.size() >= 1);
        users.forEach(user -> {
            assertTrue(user.getAge() >= 22 && user.getAge() <= 28);
        });

        log.info("年龄范围查询结果: {}", users.size());
    }

    @Test
    void testFindByPriceRange() {
        // 准备测试数据
        productRepository.saveAll(List.of(
                createProduct("价格产品A", "描述A", new BigDecimal("50.00"), 10),
                createProduct("价格产品B", "描述B", new BigDecimal("100.00"), 20),
                createProduct("价格产品C", "描述C", new BigDecimal("150.00"), 30)
        ));

        // 查询价格在 75-125 之间的产品
        List<Product> products = productRepository.findByPriceBetween(
                new BigDecimal("75.00"), new BigDecimal("125.00"));

        assertTrue(products.size() >= 1);
        products.forEach(product -> {
            assertTrue(product.getPrice().compareTo(new BigDecimal("75.00")) >= 0);
            assertTrue(product.getPrice().compareTo(new BigDecimal("125.00")) <= 0);
        });

        log.info("价格范围查询结果: {}", products.size());
    }

    @Test
    void testUpdateUser() {
        // 创建用户
        User user = createUser("update_test", "update@example.com", 25, new BigDecimal("500.00"));
        userRepository.save(user);

        // 更新用户
        user.setAge(26);
        user.setBalance(new BigDecimal("600.00"));
        userRepository.save(user);

        // 验证更新
        User updatedUser = userRepository.findById(user.getId());
        assertEquals(26, updatedUser.getAge());
        assertEquals(0, new BigDecimal("600.00").compareTo(updatedUser.getBalance()));

        log.info("用户更新测试通过");
    }

    @Test
    void testDeleteProduct() {
        // 创建产品
        Product product = createProduct("delete_test", "删除测试", new BigDecimal("99.99"), 50);
        productRepository.save(product);

        String productId = product.getId();

        // 删除产品
        productRepository.deleteById(productId);

        // 验证删除
        Product deletedProduct = productRepository.findById(productId);
        assertNull(deletedProduct);

        log.info("产品删除测试通过");
    }

    // ==================== 辅助方法 ====================

    private User createUser(String username, String email, Integer age, BigDecimal balance) {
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

    private Product createProduct(String name, String description, BigDecimal price, Integer stock) {
        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        return product;
    }
}
