package com.demo.easyquery.service;

import com.demo.easyquery.config.adapter.DatabaseFunctionAdapter;
import com.demo.easyquery.config.adapter.DatabaseFunctionAdapterFactory;
import com.demo.easyquery.config.adapter.DatabaseType;
import com.demo.easyquery.entity.Product;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * 联邦查询服务
 * 支持跨数据库的联合查询和数据关联
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FederatedQueryService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final DatabaseFunctionAdapterFactory adapterFactory;

    private final Executor executor = Executors.newFixedThreadPool(4);

    /**
     * 用户-产品关联查询结果 DTO
     */
    public static class UserProductDTO {
        private final User user;
        private final List<Product> products;
        private final BigDecimal totalProductValue;

        public UserProductDTO(User user, List<Product> products) {
            this.user = user;
            this.products = products;
            this.totalProductValue = products.stream()
                    .map(Product::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public User getUser() {
            return user;
        }

        public List<Product> getProducts() {
            return products;
        }

        public BigDecimal getTotalProductValue() {
            return totalProductValue;
        }

        public Integer getProductCount() {
            return products.size();
        }
    }

    /**
     * 跨库查询：用户与产品的笛卡尔积
     * 用于演示跨库数据关联
     */
    public List<UserProductDTO> queryUserProductCrossJoin() {
        log.info("执行跨库查询：用户与产品关联");

        // 并行查询两个数据库
        CompletableFuture<List<User>> usersFuture = CompletableFuture.supplyAsync(
                userRepository::findAll, executor);

        CompletableFuture<List<Product>> productsFuture = CompletableFuture.supplyAsync(
                productRepository::findAll, executor);

        // 等待查询完成
        CompletableFuture.allOf(usersFuture, productsFuture).join();

        List<User> users = usersFuture.join();
        List<Product> products = productsFuture.join();

        log.info("查询完成：{} 个用户，{} 个产品", users.size(), products.size());

        // 在应用层进行数据关联
        return users.stream()
                .map(user -> new UserProductDTO(user, products))
                .collect(Collectors.toList());
    }

    /**
     * 条件关联查询：用户余额与产品价格匹配
     */
    public List<UserProductDTO> queryUserProductsByBalance(BigDecimal minBalance) {
        log.info("执行条件关联查询：最低余额 {}", minBalance);

        // 查询满足条件的用户
        List<User> users = userRepository.findByBalanceGreaterThan(minBalance);

        // 查询所有产品
        List<Product> products = productRepository.findAll();

        // 在应用层进行数据关联和过滤
        return users.stream()
                .map(user -> {
                    // 筛选用户可以购买的产品
                    List<Product> affordableProducts = products.stream()
                            .filter(p -> p.getPrice().compareTo(user.getBalance()) <= 0)
                            .collect(Collectors.toList());
                    return new UserProductDTO(user, affordableProducts);
                })
                .filter(dto -> !dto.getProducts().isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 统计查询：跨库统计信息
     */
    public Map<String, Object> queryCrossDatabaseStatistics() {
        log.info("执行跨库统计查询");

        // 并行查询两个数据库的统计信息
        CompletableFuture<Map<String, Object>> userStatsFuture = CompletableFuture.supplyAsync(() -> {
            Map<String, Object> stats = new HashMap<>();
            List<User> users = userRepository.findAll();

            stats.put("userCount", users.size());
            stats.put("totalBalance", users.stream()
                    .map(User::getBalance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            stats.put("avgBalance", users.stream()
                    .map(User::getBalance)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(users.size()), 2, BigDecimal.ROUND_HALF_UP));

            return stats;
        }, executor);

        CompletableFuture<Map<String, Object>> productStatsFuture = CompletableFuture.supplyAsync(() -> {
            Map<String, Object> stats = new HashMap<>();
            List<Product> products = productRepository.findAll();

            stats.put("productCount", products.size());
            stats.put("totalValue", products.stream()
                    .map(Product::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            stats.put("totalStock", products.stream()
                    .map(Product::getStock)
                    .reduce(0, Integer::sum));

            return stats;
        }, executor);

        // 等待查询完成
        CompletableFuture.allOf(userStatsFuture, productStatsFuture).join();

        Map<String, Object> result = new HashMap<>();
        result.put("postgresql", userStatsFuture.join());
        result.put("dameng", productStatsFuture.join());
        result.put("queryTime", System.currentTimeMillis());

        return result;
    }

    /**
     * 使用数据库特定函数的查询示例
     */
    public Map<String, Object> queryWithDatabaseFunctions() {
        log.info("执行数据库特定函数查询");

        Map<String, Object> result = new HashMap<>();

        // PostgreSQL 函数示例
        DatabaseFunctionAdapter pgAdapter = adapterFactory.getPostgreSQLAdapter();
        result.put("postgresql", Map.of(
                "concatExample", pgAdapter.concat("username", "' - '", "email"),
                "nowFunction", pgAdapter.now(),
                "dateFormat", pgAdapter.dateFormat("create_time", "yyyy-MM-dd HH:mm:ss")
        ));

        // 达梦数据库函数示例
        DatabaseFunctionAdapter dmAdapter = adapterFactory.getDamengAdapter();
        result.put("dameng", Map.of(
                "concatExample", dmAdapter.concat("NAME", "' - '", "DESCRIPTION"),
                "nowFunction", dmAdapter.now(),
                "dateFormat", dmAdapter.dateFormat("CREATE_TIME", "yyyy-MM-dd HH:mm:ss")
        ));

        return result;
    }

    /**
     * 多表联合查询：获取用户和产品的详细信息
     */
    public List<Map<String, Object>> queryUserAndProductDetails() {
        log.info("执行多表联合查询");

        // 并行查询
        CompletableFuture<List<User>> usersFuture = CompletableFuture.supplyAsync(
                userRepository::findAll, executor);

        CompletableFuture<List<Product>> productsFuture = CompletableFuture.supplyAsync(
                productRepository::findAll, executor);

        // 等待查询完成
        CompletableFuture.allOf(usersFuture, productsFuture).join();

        List<User> users = usersFuture.join();
        List<Product> products = productsFuture.join();

        // 构建联合查询结果
        List<Map<String, Object>> results = new ArrayList<>();

        // 每个用户与所有产品的组合
        for (User user : users) {
            for (Product product : products) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("userId", user.getId());
                row.put("username", user.getUsername());
                row.put("userEmail", user.getEmail());
                row.put("userAge", user.getAge());
                row.put("userBalance", user.getBalance());
                row.put("productId", product.getId());
                row.put("productName", product.getName());
                row.put("productPrice", product.getPrice());
                row.put("productStock", product.getStock());
                row.put("canAfford", user.getBalance().compareTo(product.getPrice()) >= 0);
                results.add(row);
            }
        }

        log.info("联合查询完成，共 {} 条记录", results.size());
        return results;
    }

    /**
     * 按价格区间统计用户购买力
     */
    public Map<String, Object> analyzeUserPurchasingPower() {
        log.info("分析用户购买力");

        List<User> users = userRepository.findAll();
        List<Product> products = productRepository.findAll();

        // 定义价格区间
        Map<String, Integer> priceRanges = new LinkedHashMap<>();
        priceRanges.put("0-1000", 1000);
        priceRanges.put("1000-5000", 5000);
        priceRanges.put("5000-10000", 10000);
        priceRanges.put("10000+", Integer.MAX_VALUE);

        Map<String, Object> result = new HashMap<>();

        for (Map.Entry<String, Integer> entry : priceRanges.entrySet()) {
            String range = entry.getKey();
            int maxPrice = entry.getValue();

            // 统计可以购买该价格区间产品的用户数量
            List<Product> rangeProducts = products.stream()
                    .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(maxPrice)) <= 0)
                    .collect(Collectors.toList());

            long userCount = users.stream()
                    .filter(u -> rangeProducts.stream()
                            .anyMatch(p -> u.getBalance().compareTo(p.getPrice()) >= 0))
                    .count();

            result.put(range, Map.of(
                    "productCount", rangeProducts.size(),
                    "userCanAfford", userCount
            ));
        }

        return result;
    }

    /**
     * 分页联合查询
     */
    public Map<String, Object> queryUserProductPaginated(int page, int size) {
        log.info("执行分页联合查询：page={}, size={}", page, size);

        // 查询所有数据（在应用层分页）
        List<UserProductDTO> allResults = queryUserProductCrossJoin();

        // 应用层分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, allResults.size());

        List<UserProductDTO> pageResults = allResults.subList(start, end);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResults);
        result.put("page", page);
        result.put("size", size);
        result.put("totalElements", allResults.size());
        result.put("totalPages", (int) Math.ceil((double) allResults.size() / size));

        return result;
    }
}
