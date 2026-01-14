package com.demo.easyquery.repository.pg;

import com.demo.easyquery.dto.UserProductDTO;
import com.demo.easyquery.dto.UserProductStatsDTO;
import com.demo.easyquery.dto.proxy.UserProductDTOProxy;
import com.demo.easyquery.dto.proxy.UserProductStatsDTOProxy;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.entity.pg.PgUser;
import com.demo.easyquery.entity.pg.PgProduct;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户数据访问类 (PostgreSQL - Easy-Query)
 */
@Repository
public class UserRepository {

    private final EasyEntityQuery easyEntityQuery;

    public UserRepository(@Qualifier("pgEasyEntityQuery") EasyEntityQuery easyEntityQuery) {
        this.easyEntityQuery = easyEntityQuery;
    }

    /**
     * 查询所有用户
     */
    public List<User> findAll() {
        return easyEntityQuery.queryable(User.class).toList();
    }

    /**
     * 根据ID查询用户
     */
    public User findById(String id) {
        return easyEntityQuery.queryable(User.class)
                .where(u -> u.id().eq(id))
                .singleOrNull();
    }

    /**
     * 根据用户名查询
     */
    public List<User> findByUsername(String username) {
        return easyEntityQuery.queryable(User.class)
                .where(u -> u.username().eq(username))
                .toList();
    }

    /**
     * 根据年龄范围查询
     */
    public List<User> findByAgeBetween(Integer minAge, Integer maxAge) {
        return easyEntityQuery.queryable(User.class)
                .where(u -> u.age().ge(minAge))
                .where(u -> u.age().le(maxAge))
                .toList();
    }

    /**
     * 查询余额大于指定值的用户
     */
    public List<User> findByBalanceGreaterThan(BigDecimal minBalance) {
        return easyEntityQuery.queryable(User.class)
                .where(u -> u.balance().gt(minBalance))
                .toList();
    }

    /**
     * 计算所有用户的总余额
     */
    public BigDecimal sumBalance() {
        return easyEntityQuery.queryable(User.class)
                .sumOrNull(u -> u.balance());
    }

    /**
     * 保存用户（插入）
     */
    public User save(User user) {
        easyEntityQuery.insertable(user).executeRows();
        return user;
    }

    /**
     * 批量保存用户
     */
    public void saveAll(List<User> users) {
        easyEntityQuery.insertable(users).executeRows();
    }

    /**
     * 根据ID删除用户
     */
    public void deleteById(String id) {
        easyEntityQuery.deletable(User.class)
                .where(u -> u.id().eq(id))
                .executeRows();
    }

    /**
     * 获取用户总数
     */
    public long count() {
        return easyEntityQuery.queryable(User.class).count();
    }

    // ========== 同库关联查询方法 (PostgreSQL) - 使用原生 JOIN 语法 ==========

    /**
     * 查询用户及其可购买的产品（余额 >= 产品价格）
     * 使用 Easy Query 原生 LEFT JOIN 语法在数据库层面实现关联查询
     */
    public List<UserProductDTO> queryUsersWithAffordableProducts() {
        return easyEntityQuery.queryable(PgUser.class)
                .leftJoin(PgProduct.class, (u, p) -> u.balance().ge(p.price()))
                .select((u, p) -> {
                    UserProductDTOProxy r = new UserProductDTOProxy();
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
     * 查询所有用户和产品的组合（PostgreSQL同库关联）
     * 使用 Easy Query 原生 CROSS JOIN 语法
     */
    public List<UserProductDTO> queryAllUserProductCombinations() {
        // 获取所有用户和产品
        List<PgUser> users = easyEntityQuery.queryable(PgUser.class).toList();
        List<PgProduct> products = easyEntityQuery.queryable(PgProduct.class).toList();

        // 创建所有组合
        List<UserProductDTO> result = new java.util.ArrayList<>();
        for (PgUser user : users) {
            for (PgProduct product : products) {
                UserProductDTO dto = new UserProductDTO();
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
                if (canAfford && product.getPrice().compareTo(BigDecimal.ZERO) > 0) {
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
     * 统计PostgreSQL数据库中每个用户可购买的产品数量
     * 使用 Easy Query 原生 LEFT JOIN + GROUP BY 语法
     * 简化版本：先获取原始数据，然后在内存中聚合
     */
    public List<UserProductStatsDTO> countAffordableProductsPerUser() {
        // 先获取总产品数
        long totalProductCount = easyEntityQuery.queryable(PgProduct.class).count();

        // 使用原生 JOIN 获取用户和产品的关联数据
        List<UserProductDTO> userProducts = easyEntityQuery.queryable(PgUser.class)
                .leftJoin(PgProduct.class, (u, p) -> u.balance().ge(p.price()))
                .select((u, p) -> {
                    UserProductDTOProxy r = new UserProductDTOProxy();
                    r.userId().set(u.id());
                    r.username().set(u.username());
                    r.userBalance().set(u.balance());
                    return r;
                })
                .toList();

        // 在内存中按用户ID分组统计
        return userProducts.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    UserProductDTO::getUserId,
                    java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.toList(),
                        list -> {
                            UserProductStatsDTO stats = new UserProductStatsDTO();
                            UserProductDTO first = list.get(0);
                            stats.setUserId(first.getUserId());
                            stats.setUsername(first.getUsername());
                            stats.setBalance(first.getUserBalance());
                            stats.setAffordableProductCount((long) list.size());
                            stats.setTotalProductCount(totalProductCount);
                            return stats;
                        }
                    )
                ))
                .values()
                .stream()
                .toList();
    }
}
