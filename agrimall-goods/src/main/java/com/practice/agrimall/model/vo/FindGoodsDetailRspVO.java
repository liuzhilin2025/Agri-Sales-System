package com.practice.agrimall.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description: 商品详情出参
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindGoodsDetailRspVO {

    private Long id;

    private String goodsName;

    private String subtitle;

    private String cover;

    /** 多图（JSON 字段，JacksonTypeHandler 映射为 List） */
    private List<String> images;

    private BigDecimal price;

    private BigDecimal originPrice;

    private String origin;

    /** 种植模式 */
    private String plantMode;

    /** 采摘时间 */
    private LocalDate harvestTime;

    /** 保质期（天） */
    private Integer shelfLifeDay;

    private String unit;

    private Integer stock;

    private Integer sales;

    /** 富文本详情，只有详情接口才查 */
    private String detail;

    private Long categoryId;

    private Long shopId;

    private String shopName;
}
