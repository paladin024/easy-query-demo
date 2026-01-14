package com.demo.easyquery.entity.dm;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.demo.easyquery.entity.dm.proxy.DmUserProxy;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类 (达梦数据库)
 */
@Data
@EntityProxy
@Table("T_USER")
public class DmUser implements ProxyEntityAvailable<DmUser, DmUserProxy> {

    @Column(primaryKey = true)
    private String id;

    private String username;

    private String email;

    private Integer age;

    private BigDecimal balance;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
