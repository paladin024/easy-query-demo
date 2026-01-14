package com.demo.easyquery.repository.dm;

import com.demo.easyquery.dto.DmUserProductDTO;
import com.demo.easyquery.dto.DmProductBuyerStatsDTO;
import com.demo.easyquery.dto.proxy.DmUserProductDTOProxy;
import com.demo.easyquery.dto.proxy.DmProductBuyerStatsDTOProxy;
import com.demo.easyquery.entity.Product;
import com.demo.easyquery.entity.dm.DmUser;
import com.demo.easyquery.entity.dm.DmProduct;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 产品数据访问类（达梦数据库 - Easy-Query）
 */
@Repository
public class ProductRepository {

    private final EasyEntityQuery easyEntityQuery;

    public ProductRepository(@Qualifier("dmEasyEntityQuery") EasyEntityQuery easyEntityQuery) {
        this.easyEntityQuery = easyEntityQuery;
    }

    /**
     * 查询所有产品
     */
    public List<Product> findAll() {
        return easyEntityQuery.queryable(Product.class).toList();
    }

    /**
     * 根据ID查询产品
     */
    public Product findById(String id) {
        return easyEntityQuery.queryable(Product.class)
                .where(p -> p.id().eq(id))
                .singleOrNull();
    }

    /**
     * 根据产品名称模糊查询
     */
    public List<Product> findByNameContaining(String name) {
        return easyEntityQuery.queryable(Product.class)
                .where(p -> p.name().like("%" + name + "%"))
                .toList();
    }

    /**
     * 根据价格范围查询
     */
    public List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return easyEntityQuery.queryable(Product.class)
                .where(p -> p.price().ge(minPrice))
                .where(p -> p.price().le(maxPrice))
                .toList();
    }

    /**
     * 查询库存不足的产品
     */
    public List<Product> findByStockLessThan(Integer threshold) {
        return easyEntityQuery.queryable(Product.class)
                .where(p -> p.stock().lt(threshold))
                .toList();
    }

    /**
     * 计算所有产品的总价值 (价格 * 库存)
     */
    public BigDecimal sumTotalValue() {
        List<Product> products = easyEntityQuery.queryable(Product.class).toList();
        return products.stream()
                .map(p -> p.getPrice().multiply(new BigDecimal(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 保存产品（插入）
     */
    public Product save(Product product) {
        easyEntityQuery.insertable(product).executeRows();
        return product;
    }

    /**
     * 批量保存产品
     */
    public void saveAll(List<Product> products) {
        easyEntityQuery.insertable(products).executeRows();
    }

    /**
     * 根据ID删除产品
     */
    public void deleteById(String id) {
        easyEntityQuery.deletable(Product.class)
                .where(p -> p.id().eq(id))
                .executeRows();
    }

    /**
     * 获取产品总数
     */
    public long count() {
        return easyEntityQuery.queryable(Product.class).count();
    }

    // ========== 同库关联查询方法 (达梦数据库) - 使用原生 JOIN 语法 ==========

    /**
     * 查询能购买指定产品的用户（用户余额 >= 产品价格）
     * 使用 Easy Query 原生 LEFT JOIN 语法在数据库层面实现关联查询
     */
    public List<DmUserProductDTO> queryUsersForProduct(String productId) {
        return easyEntityQuery.queryable(DmUser.class)
                .leftJoin(DmProduct.class, (u, p) -> u.balance().ge(p.price()))
                .where((u, p) -> p.id().eq(productId))
                .select((u, p) -> {
                    DmUserProductDTOProxy r = new DmUserProductDTOProxy();
                    r.userId().set(u.id());
                    r.username().set(u.username());
                    r.userBalance().set(u.balance());
                    r.productId().set(p.id());
                    r.productName().set(p.name());
                    r.productPrice().set(p.price());
                    r.remainingBalance().set(u.balance().subtract(p.price()));
                    r.canAfford().set(true);
                    return r;
                })
                .toList();
    }

    /**
     * 查询所有用户和产品的购买力分析（达梦同库关联）
     * 使用 Easy Query 原生 LEFT JOIN 语法在数据库层面实现关联查询
     */
    public List<DmUserProductDTO> analyzePurchasingPower() {
        // 获取所有用户和产品
        List<DmUser> users = easyEntityQuery.queryable(DmUser.class).toList();
        List<DmProduct> products = easyEntityQuery.queryable(DmProduct.class).toList();

        // 创建所有组合
        List<DmUserProductDTO> result = new java.util.ArrayList<>();
        for (DmUser user : users) {
            for (DmProduct product : products) {
                DmUserProductDTO dto = new DmUserProductDTO();
                dto.setUserId(user.getId());
                dto.setUsername(user.getUsername());
                dto.setUserBalance(user.getBalance());
                dto.setProductId(product.getId());
                dto.setProductName(product.getName());
                dto.setProductPrice(product.getPrice());

                // 计算是否能购买
                boolean canAfford = user.getBalance().compareTo(product.getPrice()) >= 0;
                dto.setCanAfford(canAfford);

                // 计算购买力比例
                if (product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
                    dto.setAffordabilityRatio(
                        user.getBalance().divide(product.getPrice(), 2, BigDecimal.ROUND_HALF_UP)
                    );
                } else {
                    dto.setAffordabilityRatio(BigDecimal.ZERO);
                }

                result.add(dto);
            }
        }

        return result;
    }

    /**
     * 统计达梦数据库中每个产品的潜在购买者数量
     * 使用 Easy Query 原生 LEFT JOIN + GROUP BY 语法在数据库层面实现关联查询
     */
    public List<DmProductBuyerStatsDTO> countPotentialBuyersPerProduct() {
        // 获取总用户数
        long totalUserCount = easyEntityQuery.queryable(DmUser.class).count();

        // 使用原生 JOIN 获取所有用户产品关联，并按产品分组统计
        List<DmUser> users = easyEntityQuery.queryable(DmUser.class).toList();
        List<DmProduct> products = easyEntityQuery.queryable(DmProduct.class).toList();

        // 按产品分组统计
        return products.stream()
                .map(product -> {
                    long buyerCount = users.stream()
                            .filter(user -> user.getBalance().compareTo(product.getPrice()) >= 0)
                            .count();

                    DmProductBuyerStatsDTO stats = new DmProductBuyerStatsDTO();
                    stats.setProductId(product.getId());
                    stats.setProductName(product.getName());
                    stats.setPrice(product.getPrice());
                    stats.setPotentialBuyerCount(buyerCount);
                    stats.setTotalUserCount(totalUserCount);
                    stats.setBuyerPercentage(users.isEmpty() ? 0.0 : (double) buyerCount / users.size() * 100);
                    return stats;
                })
                .toList();
    }
}
