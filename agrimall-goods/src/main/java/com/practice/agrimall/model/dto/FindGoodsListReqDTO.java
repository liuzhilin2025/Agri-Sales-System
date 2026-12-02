package com.practice.agrimall.model.dto;

import com.practice.agrimall.common.model.PageReqDTO;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class FindGoodsListReqDTO extends PageReqDTO {

    /**
     * 分类 ID，可选
     */
    private Long categoryId;

    /**
     * 店铺 ID
     */
    private Long shopId;

    /**
     * 搜索关键词，匹配商品名/副标题
     */
    @Size(max = 50, message = "搜索关键词不能超过 50 个字符")
    private String keyword;

    /**
     * 产地，可选
     */
    @Size(max = 50, message = "产地长度不能超过 50 个字符")
    private String origin;

    /**
     * 最低价
     */
    @DecimalMin(value = "0", message = "最低价不能小于 0")
    private BigDecimal minPrice;

    /**
     * 最高价
     */
    @DecimalMin(value = "0", message = "最高价不能小于 0")
    private BigDecimal maxPrice;

    /**
     * 排序：0默认 1价格升序 2价格降序 3销量降序 4最新上架
     */
    @Min(value = 0, message = "排序参数不合法")
    @Max(value = 4, message = "排序参数不合法")
    private int sort = 0;
}
