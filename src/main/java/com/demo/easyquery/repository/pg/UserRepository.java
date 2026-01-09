package com.demo.easyquery.repository.pg;

import com.demo.easyquery.entity.User;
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
}
