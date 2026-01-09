package com.demo.easyquery.controller;

import com.demo.easyquery.entity.User;
import com.demo.easyquery.entity.Product;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import com.demo.easyquery.service.MultiDataSourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多数据源查询 REST Controller
 * 演示如何使用 Easy-Query 同时查询两个不同的数据库
 */
@Slf4j
@RestController
@RequestMapping("/api/multi-datasource")
@RequiredArgsConstructor
public class MultiDataSourceController {

    private final MultiDataSourceService multiDataSourceService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    /**
     * 并行查询两个数据库的所有数据
     * GET /api/multi-datasource/query-all
     */
    @GetMapping("/query-all")
    public Map<String, Object> queryAll() {
        log.info("API 调用: 并行查询两个数据库");
        return multiDataSourceService.queryBothDatabases();
    }

    /**
     * 同步查询两个数据库的所有数据（用于性能对比）
     * GET /api/multi-datasource/query-all-sync
     */
    @GetMapping("/query-all-sync")
    public Map<String, Object> queryAllSync() {
        log.info("API 调用: 同步查询两个数据库");
        return multiDataSourceService.queryBothDatabasesSync();
    }

    /**
     * 查询两个数据库的统计信息
     * GET /api/multi-datasource/statistics
     */
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        log.info("API 调用: 查询统计信息");
        return multiDataSourceService.queryStatistics();
    }

    /**
     * 根据条件查询两个数据库
     * GET /api/multi-datasource/query?username=xxx&productName=xxx&minPrice=100
     */
    @GetMapping("/query")
    public Map<String, Object> queryByCondition(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) BigDecimal minPrice) {
        log.info("API 调用: 条件查询 - username={}, productName={}, minPrice={}", username, productName, minPrice);
        return multiDataSourceService.queryByCondition(username, productName, minPrice);
    }

    // ==================== PostgreSQL 用户操作 ====================

    /**
     * 查询所有用户（PostgreSQL）
     */
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 根据ID查询用户（PostgreSQL）
     */
    @GetMapping("/users/{id}")
    public User getUserById(@PathVariable String id) {
        return userRepository.findById(id);
    }

    /**
     * 根据年龄范围查询用户（PostgreSQL）
     */
    @GetMapping("/users/age-range")
    public List<User> getUsersByAgeRange(
            @RequestParam Integer minAge,
            @RequestParam Integer maxAge) {
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * 创建用户（PostgreSQL）
     */
    @PostMapping("/users")
    public Map<String, Object> createUser(@RequestBody User user) {
        User savedUser = userRepository.save(user);
        return Map.of("success", true, "message", "用户创建成功", "userId", savedUser.getId());
    }

    /**
     * 批量创建用户（PostgreSQL）
     */
    @PostMapping("/users/batch")
    public Map<String, Object> batchCreateUsers(@RequestBody List<User> users) {
        userRepository.saveAll(users);
        return Map.of("success", true, "message", "批量创建用户成功", "count", users.size());
    }

    /**
     * 更新用户（PostgreSQL）
     */
    @PutMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable String id, @RequestBody User user) {
        user.setId(id);
        User savedUser = userRepository.save(user);
        return Map.of("success", true, "message", "用户更新成功");
    }

    /**
     * 删除用户（PostgreSQL）
     */
    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable String id) {
        userRepository.deleteById(id);
        return Map.of("success", true, "message", "用户删除成功");
    }

    // ==================== 达梦数据库产品操作 ====================

    /**
     * 查询所有产品（达梦数据库）
     */
    @GetMapping("/products")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * 根据ID查询产品（达梦数据库）
     */
    @GetMapping("/products/{id}")
    public Product getProductById(@PathVariable String id) {
        return productRepository.findById(id);
    }

    /**
     * 根据价格范围查询产品（达梦数据库）
     */
    @GetMapping("/products/price-range")
    public List<Product> getProductsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    /**
     * 查询库存不足的产品（达梦数据库）
     */
    @GetMapping("/products/low-stock")
    public List<Product> getLowStockProducts(@RequestParam(defaultValue = "10") Integer threshold) {
        return productRepository.findByStockLessThan(threshold);
    }

    /**
     * 创建产品（达梦数据库）
     */
    @PostMapping("/products")
    public Map<String, Object> createProduct(@RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return Map.of("success", true, "message", "产品创建成功", "productId", savedProduct.getId());
    }

    /**
     * 批量创建产品（达梦数据库）
     */
    @PostMapping("/products/batch")
    public Map<String, Object> batchCreateProducts(@RequestBody List<Product> products) {
        productRepository.saveAll(products);
        return Map.of("success", true, "message", "批量创建产品成功", "count", products.size());
    }

    /**
     * 更新产品（达梦数据库）
     */
    @PutMapping("/products/{id}")
    public Map<String, Object> updateProduct(@PathVariable String id, @RequestBody Product product) {
        product.setId(id);
        Product savedProduct = productRepository.save(product);
        return Map.of("success", true, "message", "产品更新成功");
    }

    /**
     * 删除产品（达梦数据库）
     */
    @DeleteMapping("/products/{id}")
    public Map<String, Object> deleteProduct(@PathVariable String id) {
        productRepository.deleteById(id);
        return Map.of("success", true, "message", "产品删除成功");
    }

    // ==================== 数据库初始化 ====================

    /**
     * 健康检查
     * GET /api/multi-datasource/health
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> health = new HashMap<>();

        try {
            long userCount = userRepository.count();
            health.put("postgresql", Map.of("status", "UP", "userCount", userCount));
        } catch (Exception e) {
            health.put("postgresql", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        try {
            long productCount = productRepository.count();
            health.put("dameng", Map.of("status", "UP", "productCount", productCount));
        } catch (Exception e) {
            health.put("dameng", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        return health;
    }
}
