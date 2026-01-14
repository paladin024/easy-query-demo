package com.demo.easyquery;

import com.demo.easyquery.config.adapter.DatabaseFunctionAdapter;
import com.demo.easyquery.config.adapter.DatabaseFunctionAdapterFactory;
import com.demo.easyquery.config.adapter.DatabaseType;
import com.demo.easyquery.config.datasource.DataSource;
import com.demo.easyquery.config.datasource.DataSourceType;
import com.demo.easyquery.entity.Product;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.repository.dm.ProductRepository;
import com.demo.easyquery.repository.pg.UserRepository;
import com.demo.easyquery.service.FederatedQueryService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 联邦查询服务测试
 * 测试跨数据库联合查询、动态数据源切换和数据库特定函数
 */
@Slf4j
@SpringBootTest
public class FederatedQueryServiceTest {

    @Autowired
    private FederatedQueryService federatedQueryService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DatabaseFunctionAdapterFactory adapterFactory;

    @BeforeEach
    void setUp() {
        log.info("========================================");
        log.info("开始测试");
        log.info("========================================");
    }

    /**
     * 测试跨库用户产品关联查询
     */
    @Test
    void testQueryUserProductCrossJoin() {
        log.info("测试：跨库用户产品关联查询");

        List<FederatedQueryService.UserProductDTO> results =
                federatedQueryService.queryUserProductCrossJoin();

        assertNotNull(results);
        assertTrue(results.size() > 0);

        for (FederatedQueryService.UserProductDTO dto : results) {
            log.info("用户: {}, 产品数量: {}, 总价值: {}",
                    dto.getUser().getUsername(),
                    dto.getProductCount(),
                    dto.getTotalProductValue());
        }
    }

    /**
     * 测试条件关联查询
     */
    @Test
    void testQueryUserProductsByBalance() {
        log.info("测试：条件关联查询（余额匹配）");

        BigDecimal minBalance = new BigDecimal("500");
        List<FederatedQueryService.UserProductDTO> results =
                federatedQueryService.queryUserProductsByBalance(minBalance);

        assertNotNull(results);

        for (FederatedQueryService.UserProductDTO dto : results) {
            assertTrue(dto.getUser().getBalance().compareTo(minBalance) >= 0);
            log.info("用户: {} (余额: {}) 可购买 {} 种产品",
                    dto.getUser().getUsername(),
                    dto.getUser().getBalance(),
                    dto.getProductCount());
        }
    }

    /**
     * 测试跨库统计查询
     */
    @Test
    void testQueryCrossDatabaseStatistics() {
        log.info("测试：跨库统计查询");

        Map<String, Object> stats = federatedQueryService.queryCrossDatabaseStatistics();

        assertNotNull(stats);
        assertTrue(stats.containsKey("postgresql"));
        assertTrue(stats.containsKey("dameng"));

        Map<String, Object> pgStats = (Map<String, Object>) stats.get("postgresql");
        Map<String, Object> dmStats = (Map<String, Object>) stats.get("dameng");

        log.info("PostgreSQL 统计: 用户数={}, 总余额={}, 平均余额={}",
                pgStats.get("userCount"),
                pgStats.get("totalBalance"),
                pgStats.get("avgBalance"));

        log.info("Dameng 统计: 产品数={}, 总价值={}, 总库存={}",
                dmStats.get("productCount"),
                dmStats.get("totalValue"),
                dmStats.get("totalStock"));
    }

    /**
     * 测试数据库特定函数
     */
    @Test
    void testQueryWithDatabaseFunctions() {
        log.info("测试：数据库特定函数");

        Map<String, Object> functions = federatedQueryService.queryWithDatabaseFunctions();

        assertNotNull(functions);
        assertTrue(functions.containsKey("postgresql"));
        assertTrue(functions.containsKey("dameng"));

        log.info("PostgreSQL 函数示例: {}", functions.get("postgresql"));
        log.info("Dameng 函数示例: {}", functions.get("dameng"));
    }

    /**
     * 测试数据库函数适配器
     */
    @Test
    void testDatabaseFunctionAdapter() {
        log.info("测试：数据库函数适配器");

        // PostgreSQL 适配器
        DatabaseFunctionAdapter pgAdapter = adapterFactory.getPostgreSQLAdapter();
        assertEquals(DatabaseType.POSTGRESQL, pgAdapter.getDatabaseType());

        log.info("PostgreSQL concat: {}", pgAdapter.concat("username", "' - '", "email"));
        log.info("PostgreSQL now: {}", pgAdapter.now());
        log.info("PostgreSQL dateFormat: {}", pgAdapter.dateFormat("create_time", "yyyy-MM-dd"));
        log.info("PostgreSQL limit: {}", pgAdapter.limit(0, 10));

        // 达梦适配器
        DatabaseFunctionAdapter dmAdapter = adapterFactory.getDamengAdapter();
        assertEquals(DatabaseType.DAMENG, dmAdapter.getDatabaseType());

        log.info("Dameng concat: {}", dmAdapter.concat("NAME", "' + '", "DESCRIPTION"));
        log.info("Dameng now: {}", dmAdapter.now());
        log.info("Dameng dateFormat: {}", dmAdapter.dateFormat("CREATE_TIME", "yyyy-MM-dd"));
        log.info("Dameng limit: {}", dmAdapter.limit(0, 10));
    }

    /**
     * 测试多表联合查询详细信息
     */
    @Test
    void testQueryUserAndProductDetails() {
        log.info("测试：多表联合查询详细信息");

        List<Map<String, Object>> results = federatedQueryService.queryUserAndProductDetails();

        assertNotNull(results);
        assertTrue(results.size() > 0);

        // 打印前5条记录
        results.stream().limit(5).forEach(row -> {
            log.info("记录: 用户={}, 产品={}, 可购买={}",
                    row.get("username"),
                    row.get("productName"),
                    row.get("canAfford"));
        });
    }

    /**
     * 测试用户购买力分析
     */
    @Test
    void testAnalyzeUserPurchasingPower() {
        log.info("测试：用户购买力分析");

        Map<String, Object> analysis = federatedQueryService.analyzeUserPurchasingPower();

        assertNotNull(analysis);

        analysis.forEach((range, data) -> {
            Map<String, Object> rangeData = (Map<String, Object>) data;
            log.info("价格区间 {}: 产品数={}, 可购买用户数={}",
                    range,
                    rangeData.get("productCount"),
                    rangeData.get("userCanAfford"));
        });
    }

    /**
     * 测试分页联合查询
     */
    @Test
    void testQueryUserProductPaginated() {
        log.info("测试：分页联合查询");

        int page = 1;
        int size = 5;

        Map<String, Object> result = federatedQueryService.queryUserProductPaginated(page, size);

        assertNotNull(result);
        assertEquals(page, result.get("page"));
        assertEquals(size, result.get("size"));

        List<FederatedQueryService.UserProductDTO> content =
                (List<FederatedQueryService.UserProductDTO>) result.get("content");

        assertTrue(content.size() <= size);

        log.info("分页结果: 页码={}, 大小={}, 总记录={}, 总页数={}",
                result.get("page"),
                result.get("size"),
                result.get("totalElements"),
                result.get("totalPages"));
    }

    /**
     * 测试动态数据源切换
     * 注意：这个测试需要实际的数据源切换场景
     */
    @Test
    void testDynamicDataSourceSwitch() {
        log.info("测试：动态数据源切换（基础验证）");

        // 测试从PostgreSQL查询
        List<User> pgUsers = userRepository.findAll();
        assertNotNull(pgUsers);
        log.info("从 PostgreSQL 查询到 {} 个用户", pgUsers.size());

        // 测试从达梦数据库查询
        List<Product> dmProducts = productRepository.findAll();
        assertNotNull(dmProducts);
        log.info("从达梦数据库查询到 {} 个产品", dmProducts.size());
    }

    /**
     * 测试数据库特定函数的差异
     */
    @Test
    void testDatabaseFunctionDifferences() {
        log.info("测试：不同数据库函数的差异");

        DatabaseFunctionAdapter pgAdapter = adapterFactory.getPostgreSQLAdapter();
        DatabaseFunctionAdapter dmAdapter = adapterFactory.getDamengAdapter();

        // 测试字符串拼接的差异
        String pgConcat = pgAdapter.concat("field1", "field2");
        String dmConcat = dmAdapter.concat("field1", "field2");

        log.info("PostgreSQL 字符串拼接: {}", pgConcat);
        log.info("Dameng 字符串拼接: {}", dmConcat);

        // PostgreSQL 使用 ||，Dameng 使用 +
        assertTrue(pgConcat.contains("||"));
        assertTrue(dmConcat.contains("+"));

        // 测试当前时间函数的差异
        String pgNow = pgAdapter.now();
        String dmNow = dmAdapter.now();

        log.info("PostgreSQL 当前时间: {}", pgNow);
        log.info("Dameng 当前时间: {}", dmNow);

        // PostgreSQL 使用 NOW()，Dameng 使用 SYSDATE
        assertTrue(pgNow.contains("NOW"));
        assertTrue(dmNow.contains("SYSDATE"));
    }
}
