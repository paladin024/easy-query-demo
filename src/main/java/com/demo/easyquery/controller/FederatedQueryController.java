package com.demo.easyquery.controller;

import com.demo.easyquery.service.FederatedQueryService;
import com.demo.easyquery.service.FederatedQueryService.UserProductDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 联邦查询控制器
 * 提供跨数据库联合查询的 API
 */
@Slf4j
@RestController
@RequestMapping("/api/federated")
@RequiredArgsConstructor
public class FederatedQueryController {

    private final FederatedQueryService federatedQueryService;

    /**
     * 跨库查询：用户与产品关联
     * GET /api/federated/user-product-cross-join
     */
    @GetMapping("/user-product-cross-join")
    public List<UserProductDTO> queryUserProductCrossJoin() {
        log.info("API调用：跨库用户产品关联查询");
        return federatedQueryService.queryUserProductCrossJoin();
    }

    /**
     * 条件关联查询：用户余额与产品价格匹配
     * GET /api/federated/user-products-by-balance?minBalance=1000
     */
    @GetMapping("/user-products-by-balance")
    public List<UserProductDTO> queryUserProductsByBalance(
            @RequestParam(defaultValue = "0") BigDecimal minBalance) {
        log.info("API调用：条件关联查询，最低余额={}", minBalance);
        return federatedQueryService.queryUserProductsByBalance(minBalance);
    }

    /**
     * 跨库统计查询
     * GET /api/federated/statistics
     */
    @GetMapping("/statistics")
    public Map<String, Object> queryCrossDatabaseStatistics() {
        log.info("API调用：跨库统计查询");
        return federatedQueryService.queryCrossDatabaseStatistics();
    }

    /**
     * 数据库特定函数示例
     * GET /api/federated/database-functions
     */
    @GetMapping("/database-functions")
    public Map<String, Object> queryWithDatabaseFunctions() {
        log.info("API调用：数据库特定函数查询");
        return federatedQueryService.queryWithDatabaseFunctions();
    }

    /**
     * 多表联合查询：获取用户和产品的详细信息
     * GET /api/federated/user-product-details
     */
    @GetMapping("/user-product-details")
    public List<Map<String, Object>> queryUserAndProductDetails() {
        log.info("API调用：多表联合查询");
        return federatedQueryService.queryUserAndProductDetails();
    }

    /**
     * 用户购买力分析
     * GET /api/federated/purchasing-power-analysis
     */
    @GetMapping("/purchasing-power-analysis")
    public Map<String, Object> analyzeUserPurchasingPower() {
        log.info("API调用：用户购买力分析");
        return federatedQueryService.analyzeUserPurchasingPower();
    }

    /**
     * 分页联合查询
     * GET /api/federated/user-product-paginated?page=1&size=10
     */
    @GetMapping("/user-product-paginated")
    public Map<String, Object> queryUserProductPaginated(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("API调用：分页联合查询，page={}, size={}", page, size);
        return federatedQueryService.queryUserProductPaginated(page, size);
    }
}
