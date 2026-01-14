package com.demo.easyquery.entity.pg;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.demo.easyquery.entity.pg.proxy.PgProductProxy;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 产品实体类 (PostgreSQL)
 */
@Data
@EntityProxy
@Table("t_product")
public class PgProduct implements ProxyEntityAvailable<PgProduct, PgProductProxy> {

    @Column(primaryKey = true)
    private String id;

    private String name;

    private String description;

    private BigDecimal price;

    private Integer stock;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
