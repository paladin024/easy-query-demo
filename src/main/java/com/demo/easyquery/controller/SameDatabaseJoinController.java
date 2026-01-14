package com.demo.easyquery.controller;

import com.demo.easyquery.dto.UserProductDTO;
import com.demo.easyquery.dto.UserProductStatsDTO;
import com.demo.easyquery.dto.DmUserProductDTO;
import com.demo.easyquery.dto.DmProductBuyerStatsDTO;
import com.demo.easyquery.service.SameDatabaseJoinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 同库关联查询控制器
 * 提供在单个数据库内进行表关联查询的 REST API
 */
@Slf4j
@RestController
@RequestMapping("/api/same-db-join")
@RequiredArgsConstructor
public class SameDatabaseJoinController {

    private final SameDatabaseJoinService sameDatabaseJoinService;

    // ==================== PostgreSQL 同库关联查询 API ====================

    /**
     * 查询PostgreSQL中用户及其可购买的产品
     * GET /api/same-db-join/pg/affordable-products
     */
    @GetMapping("/pg/affordable-products")
    public Map<String, Object> getPgUserAffordableProducts() {
        log.info("API请求: 查询PostgreSQL用户可购买的产品");
        List<UserProductDTO> data = sameDatabaseJoinService.queryPgUserAffordableProducts();
        return Map.of(
                "success", true,
                "message", "查询成功",
                "database", "PostgreSQL",
                "data", data,
                "count", data.size()
        );
    }

    /**
     * 查询PostgreSQL中所有用户和产品的组合
     * GET /api/same-db-join/pg/all-combinations
     */
    @GetMapping("/pg/all-combinations")
    public Map<String, Object> getPgAllUserProductCombinations() {
        log.info("API请求: 查询PostgreSQL所有用户产品组合");
        List<UserProductDTO> data = sameDatabaseJoinService.queryPgAllUserProductCombinations();
        return Map.of(
                "success", true,
                "message", "查询成功",
                "database", "PostgreSQL",
                "data", data,
                "count", data.size()
        );
    }

    /**
     * 统计PostgreSQL中每个用户可购买的产品数量
     * GET /api/same-db-join/pg/user-product-counts
     */
    @GetMapping("/pg/user-product-counts")
    public Map<String, Object> countPgAffordableProductsPerUser() {
        log.info("API请求: 统计PostgreSQL用户可购买产品数量");
        List<UserProductStatsDTO> data = sameDatabaseJoinService.countPgAffordableProductsPerUser();
        return Map.of(
                "success", true,
                "message", "统计成功",
                "database", "PostgreSQL",
                "data", data,
                "userCount", data.size()
        );
    }

    // ==================== 达梦同库关联查询 API ====================

    /**
     * 查询达梦中能购买指定产品的用户
     * GET /api/same-db-join/dm/product/{productId}/users
     */
    @GetMapping("/dm/product/{productId}/users")
    public Map<String, Object> getDmUsersForProduct(@PathVariable String productId) {
        log.info("API请求: 查询达梦产品{}的潜在购买者", productId);
        List<DmUserProductDTO> data = sameDatabaseJoinService.queryDmUsersForProduct(productId);
        return Map.of(
                "success", true,
                "message", "查询成功",
                "database", "Dameng",
                "productId", productId,
                "data", data,
                "potentialBuyerCount", data.size()
        );
    }

    /**
     * 分析达梦中所有用户和产品的购买力
     * GET /api/same-db-join/dm/purchasing-power
     */
    @GetMapping("/dm/purchasing-power")
    public Map<String, Object> analyzeDmPurchasingPower() {
        log.info("API请求: 分析达梦购买力");
        List<DmUserProductDTO> data = sameDatabaseJoinService.analyzeDmPurchasingPower();
        return Map.of(
                "success", true,
                "message", "分析成功",
                "database", "Dameng",
                "data", data,
                "combinationCount", data.size()
        );
    }

    /**
     * 统计达梦中每个产品的潜在购买者数量
     * GET /api/same-db-join/dm/product-buyer-counts
     */
    @GetMapping("/dm/product-buyer-counts")
    public Map<String, Object> countDmPotentialBuyersPerProduct() {
        log.info("API请求: 统计达梦产品潜在购买者数量");
        List<DmProductBuyerStatsDTO> data = sameDatabaseJoinService.countDmPotentialBuyersPerProduct();
        return Map.of(
                "success", true,
                "message", "统计成功",
                "database", "Dameng",
                "data", data,
                "productCount", data.size()
        );
    }

    // ==================== 跨库数据比较 API ====================

    /**
     * 比较两个数据库中的数据统计
     * GET /api/same-db-join/compare
     */
    @GetMapping("/compare")
    public Map<String, Object> compareDatabases() {
        log.info("API请求: 跨库数据比较");
        Map<String, Object> data = sameDatabaseJoinService.compareDataBetweenDatabases();
        return Map.of(
                "success", true,
                "message", "比较成功",
                "data", data
        );
    }

    /**
     * 获取所有数据库的关联查询结果汇总
     * GET /api/same-db-join/all-results
     */
    @GetMapping("/all-results")
    public Map<String, Object> getAllResults() {
        log.info("API请求: 获取所有数据库关联查询结果");
        Map<String, Object> data = sameDatabaseJoinService.getAllDatabaseJoinResults();
        return Map.of(
                "success", true,
                "message", "查询成功",
                "data", data
        );
    }

    // ==================== 健康检查 API ====================

    /**
     * 检查指定数据库的健康状态
     * GET /api/same-db-join/health/{databaseType}
     */
    @GetMapping("/health/{databaseType}")
    public Map<String, Object> checkDatabaseHealth(@PathVariable String databaseType) {
        log.info("API请求: 检查数据库健康状态 - {}", databaseType);
        Map<String, Object> health = sameDatabaseJoinService.checkDatabaseHealth(databaseType);
        return Map.of(
                "success", true,
                "data", health
        );
    }

    /**
     * 检查所有数据库的健康状态
     * GET /api/same-db-join/health
     */
    @GetMapping("/health")
    public Map<String, Object> checkAllDatabasesHealth() {
        log.info("API请求: 检查所有数据库健康状态");
        Map<String, Object> health = sameDatabaseJoinService.checkAllDatabasesHealth();
        return Map.of(
                "success", true,
                "data", health
        );
    }

    // ==================== 综合查询 API ====================

    /**
     * 获取PostgreSQL用户产品关联汇总
     * GET /api/same-db-join/pg/summary
     */
    @GetMapping("/pg/summary")
    public Map<String, Object> getPgSummary() {
        log.info("API请求: 获取PostgreSQL用户产品关联汇总");

        long userCount = sameDatabaseJoinService.checkDatabaseHealth("pg").containsKey("userCount") ?
                (long) sameDatabaseJoinService.checkDatabaseHealth("pg").get("userCount") : 0;

        List<UserProductDTO> affordableProducts = sameDatabaseJoinService.queryPgUserAffordableProducts();

        return Map.of(
                "success", true,
                "message", "查询成功",
                "database", "PostgreSQL",
                "summary", Map.of(
                        "userCount", userCount,
                        "affordableCombinations", affordableProducts.size(),
                        "data", affordableProducts.stream().limit(20).toList()
                )
        );
    }

    /**
     * 获取达梦用户产品关联汇总
     * GET /api/same-db-join/dm/summary
     */
    @GetMapping("/dm/summary")
    public Map<String, Object> getDmSummary() {
        log.info("API请求: 获取达梦用户产品关联汇总");

        Map<String, Object> health = sameDatabaseJoinService.checkDatabaseHealth("dm");
        long productCount = health.containsKey("productCount") ? (long) health.get("productCount") : 0;

        List<DmProductBuyerStatsDTO> buyerCounts = sameDatabaseJoinService.countDmPotentialBuyersPerProduct();

        return Map.of(
                "success", true,
                "message", "查询成功",
                "database", "Dameng",
                "summary", Map.of(
                        "productCount", productCount,
                        "productsWithBuyers", buyerCounts,
                        "avgBuyerPercentage", buyerCounts.isEmpty() ? 0.0 :
                                buyerCounts.stream()
                                        .mapToDouble(DmProductBuyerStatsDTO::getBuyerPercentage)
                                        .average()
                                        .orElse(0.0)
                )
        );
    }
}
