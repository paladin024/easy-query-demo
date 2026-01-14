package com.demo.easyquery.service;

import com.demo.easyquery.config.datasource.DataSource;
import com.demo.easyquery.config.datasource.DataSourceType;
import com.demo.easyquery.entity.User;
import com.demo.easyquery.repository.pg.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 动态数据源服务示例
 * 演示如何使用 @DataSource 注解在同一实体上切换不同数据源
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicDataSourceService {

    // 注意：这里需要使用统一的Repository或动态Repository
    // 当前示例中使用UserRepository作为演示

    private final UserRepository userRepository;

    /**
     * 从默认数据源（PostgreSQL）查询用户
     */
    @DataSource("pg")
    public List<User> getUsersFromPostgreSQL() {
        log.info("从 PostgreSQL 查询用户");
        return userRepository.findAll();
    }

    /**
     * 从达梦数据库查询数据
     * 注意：这需要在达梦数据库中也有对应的User表
     */
    @DataSource(value = "dm", type = DataSourceType.DAMENG)
    public List<User> getUsersFromDameng() {
        log.info("从达梦数据库查询用户");
        // 注意：这里假设达梦数据库中也有t_user表
        // 实际使用时需要根据实际情况调整
        return userRepository.findAll();
    }

    /**
     * 使用枚举类型指定数据源
     */
    @DataSource(type = DataSourceType.POSTGRESQL)
    public List<User> getUsersWithEnumType() {
        log.info("使用枚举类型从 PostgreSQL 查询用户");
        return userRepository.findByBalanceGreaterThan(new BigDecimal("500"));
    }

    /**
     * 类级别的数据源配置
     * 该类中的所有方法默认使用PostgreSQL数据源
     */
    @DataSource("pg")
    @Service
    @RequiredArgsConstructor
    public static class PostgreSQLOnlyService {

        private final UserRepository userRepository;

        public List<User> findAllUsers() {
            log.info("PostgreSQLOnlyService: 查询所有用户");
            return userRepository.findAll();
        }

        public List<User> findRichUsers() {
            log.info("PostgreSQLOnlyService: 查询高余额用户");
            return userRepository.findByBalanceGreaterThan(new BigDecimal("1000"));
        }
    }

    /**
     * 演示方法级别覆盖类级别的数据源配置
     */
    @DataSource("pg")
    @Service
    @RequiredArgsConstructor
    public static class DataSourceOverrideService {

        private final UserRepository userRepository;

        @DataSource("pg")
        public List<User> getUsersFromPrimary() {
            log.info("从主数据源查询用户");
            return userRepository.findAll();
        }

        // 如果需要临时切换到其他数据源，可以在方法上覆盖
        // @DataSource("dm")
        // public List<User> getUsersFromSecondary() {
        //     log.info("从次要数据源查询用户");
        //     return userRepository.findAll();
        // }
    }
}
