package com.demo.easyquery.repository.pg;

import com.demo.easyquery.entity.pg.PgProduct;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 产品数据访问类（PostgreSQL - Easy-Query）
 */
@Repository
public class PgProductRepository {

    private final EasyEntityQuery easyEntityQuery;

    public PgProductRepository(@Qualifier("pgEasyEntityQuery") EasyEntityQuery easyEntityQuery) {
        this.easyEntityQuery = easyEntityQuery;
    }

    /**
     * 查询所有产品
     */
    public List<PgProduct> findAll() {
        return easyEntityQuery.queryable(PgProduct.class).toList();
    }

    /**
     * 根据ID查询产品
     */
    public PgProduct findById(String id) {
        return easyEntityQuery.queryable(PgProduct.class)
                .where(p -> p.id().eq(id))
                .singleOrNull();
    }

    /**
     * 根据产品名称模糊查询
     */
    public List<PgProduct> findByNameContaining(String name) {
        return easyEntityQuery.queryable(PgProduct.class)
                .where(p -> p.name().like("%" + name + "%"))
                .toList();
    }

    /**
     * 根据价格范围查询
     */
    public List<PgProduct> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return easyEntityQuery.queryable(PgProduct.class)
                .where(p -> p.price().ge(minPrice))
                .where(p -> p.price().le(maxPrice))
                .toList();
    }

    /**
     * 查询库存不足的产品
     */
    public List<PgProduct> findByStockLessThan(Integer threshold) {
        return easyEntityQuery.queryable(PgProduct.class)
                .where(p -> p.stock().lt(threshold))
                .toList();
    }

    /**
     * 计算所有产品的总价值 (价格 * 库存)
     */
    public BigDecimal sumTotalValue() {
        List<PgProduct> products = easyEntityQuery.queryable(PgProduct.class).toList();
        return products.stream()
                .map(p -> p.getPrice().multiply(new BigDecimal(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 保存产品（插入）
     */
    public PgProduct save(PgProduct product) {
        easyEntityQuery.insertable(product).executeRows();
        return product;
    }

    /**
     * 批量保存产品
     */
    public void saveAll(List<PgProduct> products) {
        easyEntityQuery.insertable(products).executeRows();
    }

    /**
     * 根据ID删除产品
     */
    public void deleteById(String id) {
        easyEntityQuery.deletable(PgProduct.class)
                .where(p -> p.id().eq(id))
                .executeRows();
    }

    /**
     * 获取产品总数
     */
    public long count() {
        return easyEntityQuery.queryable(PgProduct.class).count();
    }
}
