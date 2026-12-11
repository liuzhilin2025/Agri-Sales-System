package com.practice.agrimall.model.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 商品发布/编辑入参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsSaveReqDTO {

    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称不能超过 100 个字符")
    private String goodsName;

    @Size(max = 200, message = "副标题不能超过 200 个字符")
    private String subtitle;

    @NotBlank(message = "商品主图不能为空")
    @Size(max = 255, message = "主图地址过长")
    private String cover;

    @Size(max = 9, message = "商品图片最多 9 张")
    private List<String> images;

    @NotBlank(message = "产地不能为空")
    @Size(max = 50, message = "产地不能超过 50 个字符")
    private String origin;

    @Size(max = 20, message = "种植模式不能超过 20 个字符")
    private String plantMode;

    private LocalDate harvestTime;

    @Min(value = 0, message = "保质期不能为负数")
    private Integer shelfLifeDay;

    @NotBlank(message = "计量单位不能为空")
    @Size(max = 10, message = "计量单位不能超过 10 个字符")
    private String unit;

    @NotNull(message = "售价不能为空")
    @DecimalMin(value = "0.01", message = "售价必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "售价最多 8 位整数、2 位小数")
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "划线价必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "划线价最多 8 位整数、2 位小数")
    private BigDecimal originPrice;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Max(value = 999999, message = "库存超出上限")
    private Integer stock;

    @Size(max = 20000, message = "商品详情过长")
    private String detail;
}
