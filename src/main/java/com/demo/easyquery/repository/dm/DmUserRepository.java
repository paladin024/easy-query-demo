package com.demo.easyquery.repository.dm;

import com.demo.easyquery.entity.dm.DmUser;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户数据访问类 (达梦数据库 - Easy-Query)
 */
@Repository
public class DmUserRepository {

    private final EasyEntityQuery easyEntityQuery;

    public DmUserRepository(@Qualifier("dmEasyEntityQuery") EasyEntityQuery easyEntityQuery) {
        this.easyEntityQuery = easyEntityQuery;
    }

    /**
     * 查询所有用户
     */
    public List<DmUser> findAll() {
        return easyEntityQuery.queryable(DmUser.class).toList();
    }

    /**
     * 根据ID查询用户
     */
    public DmUser findById(String id) {
        return easyEntityQuery.queryable(DmUser.class)
                .where(u -> u.id().eq(id))
                .singleOrNull();
    }

    /**
     * 根据用户名查询
     */
    public List<DmUser> findByUsername(String username) {
        return easyEntityQuery.queryable(DmUser.class)
                .where(u -> u.username().eq(username))
                .toList();
    }

    /**
     * 根据年龄范围查询
     */
    public List<DmUser> findByAgeBetween(Integer minAge, Integer maxAge) {
        return easyEntityQuery.queryable(DmUser.class)
                .where(u -> u.age().ge(minAge))
                .where(u -> u.age().le(maxAge))
                .toList();
    }

    /**
     * 查询余额大于指定值的用户
     */
    public List<DmUser> findByBalanceGreaterThan(BigDecimal minBalance) {
        return easyEntityQuery.queryable(DmUser.class)
                .where(u -> u.balance().gt(minBalance))
                .toList();
    }

    /**
     * 计算所有用户的总余额
     */
    public BigDecimal sumBalance() {
        return easyEntityQuery.queryable(DmUser.class)
                .sumOrNull(u -> u.balance());
    }

    /**
     * 保存用户（插入）
     */
    public DmUser save(DmUser user) {
        easyEntityQuery.insertable(user).executeRows();
        return user;
    }

    /**
     * 批量保存用户
     */
    public void saveAll(List<DmUser> users) {
        easyEntityQuery.insertable(users).executeRows();
    }

    /**
     * 根据ID删除用户
     */
    public void deleteById(String id) {
        easyEntityQuery.deletable(DmUser.class)
                .where(u -> u.id().eq(id))
                .executeRows();
    }

    /**
     * 获取用户总数
     */
    public long count() {
        return easyEntityQuery.queryable(DmUser.class).count();
    }
}
