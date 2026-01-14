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
 *
 * API 组织结构：
 * - /api/query/pg/*    - PostgreSQL 同库联合查询
 * - /api/query/dm/*    - 达梦同库联合查询
 * - /api/query/cross/* - 跨库联合查询
 */
@Slf4j
@RestController
@RequestMapping("/api/query")
@RequiredArgsConstructor
public class UnifiedQueryController {

    private final SameDatabaseJoinService sameDatabaseJoinService;

    // ==================== PostgreSQL 同库联合查询 API ====================
    // 功能：在 PostgreSQL 数据库内进行 t_user 和 t_product 的关联查询

    /**
     * PostgreSQL 同库查询：用户可购买的产品
     * GET /api/query/pg/affordable-products
     * 查询条件：用户余额 >= 产品价格
     */
    @GetMapping("/pg/affordable-products")
    public Map<String, Object> getPgAffordableProducts() {
        log.info("API请求: [PG同库] 用户可购买的产品");
        List<UserProductDTO> data = sameDatabaseJoinService.queryPgUserAffordableProducts();
        return Map.of(
                "source", "PostgreSQL",
                "queryType", "同库联合查询 (t_user + t_product)",
                "success", true,
                "data", data,
                "count", data.size()
        );
    }

    /**
     * PostgreSQL 同库查询：所有用户产品组合
     * GET /api/query/pg/all-combinations
     */
    @GetMapping("/pg/all-combinations")
    public Map<String, Object> getPgAllCombinations() {
        log.info("API请求: [PG同库] 所有用户产品组合");
        List<UserProductDTO> data = sameDatabaseJoinService.queryPgAllUserProductCombinations();
        return Map.of(
                "source", "PostgreSQL",
                "queryType", "同库联合查询 (t_user + t_product)",
                "success", true,
                "data", data,
                "count", data.size()
        );
    }

    /**
     * PostgreSQL 同库查询：用户购买力统计
     * GET /api/query/pg/user-purchasing-stats
     */
    @GetMapping("/pg/user-purchasing-stats")
    public Map<String, Object> getPgUserPurchasingStats() {
        log.info("API请求: [PG同库] 用户购买力统计");
        List<UserProductStatsDTO> data = sameDatabaseJoinService.countPgAffordableProductsPerUser();
        return Map.of(
                "source", "PostgreSQL",
                "queryType", "同库联合查询 (t_user + t_product)",
                "success", true,
                "data", data,
                "userCount", data.size()
        );
    }

    // ==================== 达梦同库联合查询 API ====================
    // 功能：在达梦数据库内进行 T_USER 和 T_PRODUCT 的关联查询

    /**
     * 达梦同库查询：指定产品的潜在购买者
     * GET /api/query/dm/product/{productId}/buyers
     */
    @GetMapping("/dm/product/{productId}/buyers")
    public Map<String, Object> getDmProductBuyers(@PathVariable String productId) {
        log.info("API请求: [DM同库] 产品{}的潜在购买者", productId);
        List<DmUserProductDTO> data = sameDatabaseJoinService.queryDmUsersForProduct(productId);
        return Map.of(
                "source", "Dameng",
                "queryType", "同库联合查询 (T_USER + T_PRODUCT)",
                "productId", productId,
                "success", true,
                "data", data,
                "buyerCount", data.size()
        );
    }

    /**
     * 达梦同库查询：购买力分析
     * GET /api/query/dm/purchasing-power
     */
    @GetMapping("/dm/purchasing-power")
    public Map<String, Object> getDmPurchasingPower() {
        log.info("API请求: [DM同库] 购买力分析");
        List<DmUserProductDTO> data = sameDatabaseJoinService.analyzeDmPurchasingPower();
        return Map.of(
                "source", "Dameng",
                "queryType", "同库联合查询 (T_USER + T_PRODUCT)",
                "success", true,
                "data", data,
                "combinationCount", data.size()
        );
    }

    /**
     * 达梦同库查询：产品购买者统计
     * GET /api/query/dm/product-buyer-stats
     */
    @GetMapping("/dm/product-buyer-stats")
    public Map<String, Object> getDmProductBuyerStats() {
        log.info("API请求: [DM同库] 产品购买者统计");
        List<DmProductBuyerStatsDTO> data = sameDatabaseJoinService.countDmPotentialBuyersPerProduct();
        return Map.of(
                "source", "Dameng",
                "queryType", "同库联合查询 (T_USER + T_PRODUCT)",
                "success", true,
                "data", data,
                "productCount", data.size()
        );
    }

    // ==================== 跨库联合查询 API ====================
    // 功能：PostgreSQL 和达梦数据库之间的数据关联和比较

    /**
     * 跨库查询：数据库数据对比
     * GET /api/query/cross/compare
     * 对比两个数据库中的用户数、产品数、余额总和等
     */
    @GetMapping("/cross/compare")
    public Map<String, Object> compareDatabases() {
        log.info("API请求: [跨库] 数据库对比");
        Map<String, Object> data = sameDatabaseJoinService.compareDataBetweenDatabases();
        return Map.of(
                "source", "PostgreSQL + Dameng",
                "queryType", "跨库联合查询",
                "success", true,
                "data", data
        );
    }

    /**
     * 跨库查询：所有数据库汇总
     * GET /api/query/cross/all-results
     */
    @GetMapping("/cross/all-results")
    public Map<String, Object> getAllCrossResults() {
        log.info("API请求: [跨库] 所有数据库汇总");
        Map<String, Object> data = sameDatabaseJoinService.getAllDatabaseJoinResults();
        return Map.of(
                "source", "PostgreSQL + Dameng",
                "queryType", "跨库联合查询",
                "success", true,
                "data", data
        );
    }

    // ==================== 健康检查 API ====================

    /**
     * 检查指定数据库的健康状态
     * GET /api/query/health/{databaseType}
     * databaseType: pg | dm
     */
    @GetMapping("/health/{databaseType}")
    public Map<String, Object> checkDatabaseHealth(@PathVariable String databaseType) {
        log.info("API请求: 健康检查 - {}", databaseType);
        Map<String, Object> health = sameDatabaseJoinService.checkDatabaseHealth(databaseType);
        return Map.of(
                "success", true,
                "data", health
        );
    }

    /**
     * 检查所有数据库的健康状态
     * GET /api/query/health
     */
    @GetMapping("/health")
    public Map<String, Object> checkAllDatabasesHealth() {
        log.info("API请求: 所有数据库健康检查");
        Map<String, Object> health = sameDatabaseJoinService.checkAllDatabasesHealth();
        return Map.of(
                "success", true,
                "data", health
        );
    }

    // ==================== 查询类型说明 API ====================

    /**
     * 获取可用的查询类型说明
     * GET /api/query/info
     */
    @GetMapping("/info")
    public Map<String, Object> getQueryInfo() {
        return Map.of(
                "success", true,
                "apiVersion", "v1.0",
                "queryTypes", Map.of(
                        "PostgreSQL同库", List.of(
                                Map.of("path", "/api/query/pg/affordable-products",
                                       "description", "用户可购买的产品",
                                       "tables", "t_user + t_product"),
                                Map.of("path", "/api/query/pg/all-combinations",
                                       "description", "所有用户产品组合",
                                       "tables", "t_user + t_product"),
                                Map.of("path", "/api/query/pg/user-purchasing-stats",
                                       "description", "用户购买力统计",
                                       "tables", "t_user + t_product")
                        ),
                        "达梦同库", List.of(
                                Map.of("path", "/api/query/dm/product/{id}/buyers",
                                       "description", "产品潜在购买者",
                                       "tables", "T_USER + T_PRODUCT"),
                                Map.of("path", "/api/query/dm/purchasing-power",
                                       "description", "购买力分析",
                                       "tables", "T_USER + T_PRODUCT"),
                                Map.of("path", "/api/query/dm/product-buyer-stats",
                                       "description", "产品购买者统计",
                                       "tables", "T_USER + T_PRODUCT")
                        ),
                        "跨库", List.of(
                                Map.of("path", "/api/query/cross/compare",
                                       "description", "数据库对比",
                                       "databases", "PostgreSQL + Dameng"),
                                Map.of("path", "/api/query/cross/all-results",
                                       "description", "所有数据库汇总",
                                       "databases", "PostgreSQL + Dameng")
                        )
                ),
                "databaseSchema", Map.of(
                        "PostgreSQL", "t_user (用户) + t_product (产品)",
                        "Dameng", "T_USER (用户) + T_PRODUCT (产品)"
                )
        );
    }
}
