package com.demo.easyquery.service;

import com.demo.easyquery.dto.UserProductDTO;
import com.demo.easyquery.dto.UserProductStatsDTO;
import com.demo.easyquery.dto.DmUserProductDTO;
import com.demo.easyquery.dto.DmProductBuyerStatsDTO;
import com.demo.easyquery.repository.dm.DmUserRepository;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.PgProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * 同库关联查询服务
 * 提供在单个数据库内进行表关联查询的能力
 */
@Slf4j
@Service
public class SameDatabaseJoinService {

    private final UserRepository pgUserRepository;
    private final PgProductRepository pgProductRepository;
    private final DmUserRepository dmUserRepository;
    private final ProductRepository dmProductRepository;

    public SameDatabaseJoinService(
            UserRepository pgUserRepository,
            PgProductRepository pgProductRepository,
            DmUserRepository dmUserRepository,
            ProductRepository dmProductRepository) {
        this.pgUserRepository = pgUserRepository;
        this.pgProductRepository = pgProductRepository;
        this.dmUserRepository = dmUserRepository;
        this.dmProductRepository = dmProductRepository;
    }

    // ==================== PostgreSQL 同库关联查询 ====================

    /**
     * 查询PostgreSQL中用户及其可购买的产品
     */
    public List<UserProductDTO> queryPgUserAffordableProducts() {
        log.info("执行PostgreSQL同库关联查询：用户可购买的产品");
        return pgUserRepository.queryUsersWithAffordableProducts();
    }

    /**
     * 查询PostgreSQL中所有用户和产品的组合
     */
    public List<UserProductDTO> queryPgAllUserProductCombinations() {
        log.info("执行PostgreSQL同库关联查询：所有用户产品组合");
        return pgUserRepository.queryAllUserProductCombinations();
    }

    /**
     * 统计PostgreSQL中每个用户可购买的产品数量
     */
    public List<UserProductStatsDTO> countPgAffordableProductsPerUser() {
        log.info("执行PostgreSQL同库统计：用户可购买产品数量");
        return pgUserRepository.countAffordableProductsPerUser();
    }

    // ==================== 达梦同库关联查询 ====================

    /**
     * 查询达梦中能购买指定产品的用户
     */
    public List<DmUserProductDTO> queryDmUsersForProduct(String productId) {
        log.info("执行达梦同库关联查询：产品{}的潜在购买者", productId);
        return dmProductRepository.queryUsersForProduct(productId);
    }

    /**
     * 分析达梦中所有用户和产品的购买力
     */
    public List<DmUserProductDTO> analyzeDmPurchasingPower() {
        log.info("执行达梦同库关联查询：购买力分析");
        return dmProductRepository.analyzePurchasingPower();
    }

    /**
     * 统计达梦中每个产品的潜在购买者数量
     */
    public List<DmProductBuyerStatsDTO> countDmPotentialBuyersPerProduct() {
        log.info("执行达梦同库统计：产品潜在购买者数量");
        return dmProductRepository.countPotentialBuyersPerProduct();
    }

    // ==================== 跨库数据比较 ====================

    /**
     * 比较两个数据库中的数据统计
     * 返回用户数、产品数等统计信息的对比
     */
    public Map<String, Object> compareDataBetweenDatabases() {
        log.info("执行跨库数据比较");

        // 并行获取两个数据库的统计数据
        CompletableFuture<Map<String, Object>> pgStatsFuture = CompletableFuture.supplyAsync(() -> {
            Map<String, Object> stats = new HashMap<>();
            stats.put("database", "PostgreSQL");
            stats.put("userCount", pgUserRepository.count());
            stats.put("productCount", pgProductRepository.count());
            stats.put("userSumBalance", pgUserRepository.sumBalance());
            stats.put("productTotalValue", pgProductRepository.sumTotalValue());
            return stats;
        });

        CompletableFuture<Map<String, Object>> dmStatsFuture = CompletableFuture.supplyAsync(() -> {
            Map<String, Object> stats = new HashMap<>();
            stats.put("database", "Dameng");
            stats.put("userCount", dmUserRepository.count());
            stats.put("productCount", dmProductRepository.count());
            stats.put("userSumBalance", dmUserRepository.sumBalance());
            stats.put("productTotalValue", dmProductRepository.sumTotalValue());
            return stats;
        });

        try {
            Map<String, Object> pgStats = pgStatsFuture.get();
            Map<String, Object> dmStats = dmStatsFuture.get();

            Map<String, Object> result = new HashMap<>();
            result.put("postgresql", pgStats);
            result.put("dameng", dmStats);
            result.put("comparison", calculateComparison(pgStats, dmStats));
            result.put("timestamp", System.currentTimeMillis());

            return result;
        } catch (InterruptedException | ExecutionException e) {
            log.error("跨库数据比较失败", e);
            throw new RuntimeException("跨库数据比较失败", e);
        }
    }

    /**
     * 计算两个数据库统计数据的差异
     */
    private Map<String, Object> calculateComparison(Map<String, Object> pgStats, Map<String, Object> dmStats) {
        Map<String, Object> comparison = new HashMap<>();

        long pgUserCount = (long) pgStats.get("userCount");
        long dmUserCount = (long) dmStats.get("userCount");
        comparison.put("userCountDiff", pgUserCount - dmUserCount);

        long pgProductCount = (long) pgStats.get("productCount");
        long dmProductCount = (long) dmStats.get("productCount");
        comparison.put("productCountDiff", pgProductCount - dmProductCount);

        comparison.put("hasDataInBoth", pgUserCount > 0 && dmUserCount > 0);
        comparison.put("dataSyncStatus", pgUserCount == dmUserCount && pgProductCount == dmProductCount ?
                "SYNCED" : "DIFFERENT");

        return comparison;
    }

    // ==================== 综合查询 ====================

    /**
     * 获取所有数据库的关联查询结果汇总
     */
    public Map<String, Object> getAllDatabaseJoinResults() {
        log.info("执行所有数据库的关联查询汇总");

        Map<String, Object> result = new HashMap<>();

        // PostgreSQL 结果
        List<UserProductDTO> pgAffordable = queryPgUserAffordableProducts();
        result.put("pgAffordableCombinations", pgAffordable.size());
        result.put("pgAffordableDetails", pgAffordable.stream().limit(10).toList()); // 限制返回数量

        // 达梦结果
        List<DmUserProductDTO> dmAnalysis = analyzeDmPurchasingPower();
        result.put("dmAnalysisCombinations", dmAnalysis.size());
        result.put("dmAffordabilityRatio", dmAnalysis.stream()
                .filter(dto -> dto.getAffordabilityRatio() != null)
                .mapToDouble(dto -> dto.getAffordabilityRatio().doubleValue())
                .average()
                .orElse(0.0));

        // 跨库比较
        result.put("crossDatabaseComparison", compareDataBetweenDatabases());

        return result;
    }

    /**
     * 查询指定数据库的健康状态
     */
    public Map<String, Object> checkDatabaseHealth(String databaseType) {
        log.info("检查数据库健康状态: {}", databaseType);

        Map<String, Object> health = new HashMap<>();
        health.put("databaseType", databaseType);
        health.put("timestamp", System.currentTimeMillis());

        try {
            if ("postgresql".equalsIgnoreCase(databaseType) || "pg".equalsIgnoreCase(databaseType)) {
                health.put("status", "UP");
                health.put("userCount", pgUserRepository.count());
                health.put("productCount", pgProductRepository.count());
                health.put("details", "PostgreSQL数据库连接正常");
            } else if ("dameng".equalsIgnoreCase(databaseType) || "dm".equalsIgnoreCase(databaseType)) {
                health.put("status", "UP");
                health.put("userCount", dmUserRepository.count());
                health.put("productCount", dmProductRepository.count());
                health.put("details", "达梦数据库连接正常");
            } else {
                health.put("status", "UNKNOWN");
                health.put("details", "未知数据库类型: " + databaseType);
            }
        } catch (Exception e) {
            log.error("数据库健康检查失败: {}", databaseType, e);
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
        }

        return health;
    }

    /**
     * 获取所有数据库的健康状态
     */
    public Map<String, Object> checkAllDatabasesHealth() {
        log.info("检查所有数据库健康状态");

        Map<String, Object> result = new HashMap<>();
        result.put("timestamp", System.currentTimeMillis());
        result.put("databases", Arrays.asList(
                checkDatabaseHealth("postgresql"),
                checkDatabaseHealth("dameng")
        ));

        boolean allUp = ((List<Map<String, Object>>) result.get("databases")).stream()
                .allMatch(db -> "UP".equals(db.get("status")));

        result.put("overallStatus", allUp ? "ALL_UP" : "PARTIAL_DOWN");

        return result;
    }
}
