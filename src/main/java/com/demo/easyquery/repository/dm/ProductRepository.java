package com.demo.easyquery.repository.dm;

import com.demo.easyquery.entity.Product;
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
}
