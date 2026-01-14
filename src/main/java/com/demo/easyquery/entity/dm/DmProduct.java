package com.demo.easyquery.entity.dm;

import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import com.demo.easyquery.entity.dm.proxy.DmProductProxy;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 产品实体类 (达梦数据库)
 */
@Data
@EntityProxy
@Table("T_PRODUCT")
public class DmProduct implements ProxyEntityAvailable<DmProduct, DmProductProxy> {

    @Column(primaryKey = true)
    private String id;

    private String name;

    private String description;

    private BigDecimal price;

    private Integer stock;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
