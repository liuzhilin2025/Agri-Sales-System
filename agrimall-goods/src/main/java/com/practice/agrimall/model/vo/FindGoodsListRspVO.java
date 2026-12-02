package com.practice.agrimall.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindGoodsListRspVO {

    private Long id;

    private String goodsName;

    private String subtitle;

    private String cover;

    private BigDecimal price;

    /**
     * 划线价
     */
    private BigDecimal originPrice;

    /**
     * 产地
     */
    private String origin;

    /**
     * 计量单位：斤/箱/件
     */
    private String unit;

    private Integer sales;

    private Integer stock;

    private Long categoryId;

    private Long shopId;

    private String shopName;

    /** 商品状态：0下架 1上架 */
    private Integer status;

    /** 审核状态：0待审 1通过 2驳回 */
    private Integer auditStatus;

    /** 上架时间，前端展示"3 天前上架"，也用于验证排序 */
    private LocalDateTime createTime;
}
