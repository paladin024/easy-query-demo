package com.demo.easyquery.entity.pg;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.demo.easyquery.entity.pg.proxy.PgUserProxy;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类 (PostgreSQL)
 */
@Data
@EntityProxy
@Table("t_user")
public class PgUser implements ProxyEntityAvailable<PgUser, PgUserProxy> {

    @Column(primaryKey = true)
    private String id;

    private String username;

    private String email;

    private Integer age;

    private BigDecimal balance;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
