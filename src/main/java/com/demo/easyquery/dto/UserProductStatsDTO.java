package com.demo.easyquery.dto;

import com.easy.query.core.annotation.EntityProxy;
import com.demo.easyquery.dto.proxy.UserProductStatsDTOProxy;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

/**
 * 用户产品统计 DTO
 * 用于统计每个用户可购买的产品数量
 */
@Data
@FieldNameConstants
@EntityProxy
public class UserProductStatsDTO implements ProxyEntityAvailable<UserProductStatsDTO, UserProductStatsDTOProxy> {
    /** 用户ID */
    private String userId;

    /** 用户名 */
    private String username;

    /** 用户余额 */
    private java.math.BigDecimal balance;

    /** 可购买产品数量 */
    private Long affordableProductCount;

    /** 总产品数量 */
    private Long totalProductCount;
}
