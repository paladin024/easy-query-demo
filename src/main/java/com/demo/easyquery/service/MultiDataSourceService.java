package com.demo.easyquery.service;

import com.demo.easyquery.entity.User;
import com.demo.easyquery.entity.Product;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * 多数据源查询服务
 * 演示如何同时查询两个不同的数据库（PostgreSQL 和 达梦）
 */
@Slf4j
@Service
public class MultiDataSourceService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final Executor executor = Executors.newFixedThreadPool(2);

    public MultiDataSourceService(UserRepository userRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    /**
     * 并行查询两个数据库的数据
     */
    public Map<String, Object> queryBothDatabases() {
        log.info("开始并行查询两个数据库...");

        CompletableFuture<List<User>> usersFuture = CompletableFuture.supplyAsync(
                userRepository::findAll, executor);

        CompletableFuture<List<Product>> productsFuture = CompletableFuture.supplyAsync(
                productRepository::findAll, executor);

        CompletableFuture.allOf(usersFuture, productsFuture).join();

        try {
            List<User> users = usersFuture.get();
            List<Product> products = productsFuture.get();

            log.info("PostgreSQL 用户数: {}, 达梦数据库产品数: {}", users.size(), products.size());

            Map<String, Object> result = new HashMap<>();
            result.put("pgUsers", users);
            result.put("dmProducts", products);
            result.put("pgUserCount", users.size());
            result.put("dmProductCount", products.size());
            result.put("queryTime", System.currentTimeMillis());

            return result;

        } catch (Exception e) {
            log.error("查询失败: {}", e.getMessage(), e);
            throw new RuntimeException("多数据源查询失败", e);
        }
    }

    /**
     * 查询两个数据库的统计信息
     */
    public Map<String, Object> queryStatistics() {
        log.info("开始查询两个数据库的统计信息...");

        CompletableFuture<Long> userCountFuture = CompletableFuture.supplyAsync(
                userRepository::count, executor);

        CompletableFuture<BigDecimal> userBalanceFuture = CompletableFuture.supplyAsync(
                userRepository::sumBalance, executor);

        CompletableFuture<Long> productCountFuture = CompletableFuture.supplyAsync(
                productRepository::count, executor);

        CompletableFuture<BigDecimal> productValueFuture = CompletableFuture.supplyAsync(
                productRepository::sumTotalValue, executor);

        CompletableFuture.allOf(userCountFuture, userBalanceFuture, productCountFuture, productValueFuture).join();

        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("postgresql", Map.of(
                    "userCount", userCountFuture.get(),
                    "totalBalance", userBalanceFuture.get()
            ));
            stats.put("dameng", Map.of(
                    "productCount", productCountFuture.get(),
                    "totalValue", productValueFuture.get()
            ));
            stats.put("queryTime", System.currentTimeMillis());

            log.info("统计查询完成: PostgreSQL - {} 用户, 总余额 {}; 达梦数据库 - {} 产品, 总价值 {}",
                    userCountFuture.get(), userBalanceFuture.get(),
                    productCountFuture.get(), productValueFuture.get());

            return stats;

        } catch (Exception e) {
            log.error("统计查询失败: {}", e.getMessage(), e);
            throw new RuntimeException("统计查询失败", e);
        }
    }

    /**
     * 同步查询两个数据库（顺序执行）
     */
    public Map<String, Object> queryBothDatabasesSync() {
        log.info("开始同步查询两个数据库...");

        long startTime = System.currentTimeMillis();

        List<User> users = userRepository.findAll();
        List<Product> products = productRepository.findAll();

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        log.info("同步查询完成，耗时: {} ms", duration);

        Map<String, Object> result = new HashMap<>();
        result.put("pgUsers", users);
        result.put("dmProducts", products);
        result.put("pgUserCount", users.size());
        result.put("dmProductCount", products.size());
        result.put("queryDuration", duration);

        return result;
    }

    /**
     * 根据条件查询两个数据库
     */
    public Map<String, Object> queryByCondition(String username, String productName, BigDecimal minPrice) {
        log.info("根据条件查询 - 用户名: {}, 产品名: {}, 最低价格: {}", username, productName, minPrice);

        CompletableFuture<List<User>> usersFuture = CompletableFuture.supplyAsync(() -> {
            if (username != null && !username.isEmpty()) {
                return userRepository.findByUsername(username);
            }
            return userRepository.findAll();
        }, executor);

        CompletableFuture<List<Product>> productsFuture = CompletableFuture.supplyAsync(() -> {
            if (productName != null && !productName.isEmpty()) {
                return productRepository.findByNameContaining(productName);
            } else if (minPrice != null) {
                return productRepository.findByPriceBetween(minPrice, BigDecimal.valueOf(Integer.MAX_VALUE));
            }
            return productRepository.findAll();
        }, executor);

        CompletableFuture.allOf(usersFuture, productsFuture).join();

        try {
            Map<String, Object> result = new HashMap<>();
            result.put("users", usersFuture.get());
            result.put("products", productsFuture.get());
            result.put("queryTime", System.currentTimeMillis());

            return result;

        } catch (Exception e) {
            log.error("条件查询失败: {}", e.getMessage(), e);
            throw new RuntimeException("条件查询失败", e);
        }
    }
}
