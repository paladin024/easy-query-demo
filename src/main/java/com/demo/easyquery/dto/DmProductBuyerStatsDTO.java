package com.demo.easyquery.dto;

import com.easy.query.core.annotation.EntityProxy;
import com.demo.easyquery.dto.proxy.DmProductBuyerStatsDTOProxy;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

/**
 * 达梦数据库 - 产品买家统计 DTO
 */
@Data
@FieldNameConstants
@EntityProxy
public class DmProductBuyerStatsDTO implements ProxyEntityAvailable<DmProductBuyerStatsDTO, DmProductBuyerStatsDTOProxy> {
    /** 产品ID */
    private String productId;

    /** 产品名称 */
    private String productName;

    /** 产品价格 */
    private java.math.BigDecimal price;

    /** 潜在购买者数量 */
    private Long potentialBuyerCount;

    /** 总用户数量 */
    private Long totalUserCount;

    /** 购买者百分比 */
    private Double buyerPercentage;
}
