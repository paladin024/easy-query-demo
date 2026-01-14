package com.demo.easyquery.dto;

import com.easy.query.core.annotation.EntityProxy;
import com.demo.easyquery.dto.proxy.DmUserProductDTOProxy;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

/**
 * 达梦数据库 - 用户产品关联 DTO
 */
@Data
@FieldNameConstants
@EntityProxy
public class DmUserProductDTO implements ProxyEntityAvailable<DmUserProductDTO, DmUserProductDTOProxy> {
    /** 用户ID */
    private String userId;

    /** 用户名 */
    private String username;

    /** 用户余额 */
    private java.math.BigDecimal userBalance;

    /** 产品ID */
    private String productId;

    /** 产品名称 */
    private String productName;

    /** 产品价格 */
    private java.math.BigDecimal productPrice;

    /** 剩余余额 (用户余额 - 产品价格) */
    private java.math.BigDecimal remainingBalance;

    /** 是否可购买 */
    private Boolean canAfford;

    /** 购买力比例 (用户余额 / 产品价格) */
    private java.math.BigDecimal affordabilityRatio;
}
