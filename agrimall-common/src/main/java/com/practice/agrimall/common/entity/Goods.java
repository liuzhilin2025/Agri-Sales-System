package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: 商品表
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value = "sys_goods", autoResultMap = true)
public class Goods {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private Long categoryId;

    private String goodsName;

    /**
     * 副标题
     */
    private String subtitle;

    /**
     * 主图
     */
    private String cover;

    /**
     * 商品多图数组
     * 数据库类型是 JSON，在 Java 中直接映射为 List<String>
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /**
     * 产地
     */
    private String origin;

    /**
     * 种植模式：露天/大棚/有机
     */
    private String plantMode;

    /**
     * 采摘时间
     */
    private LocalDate harvestTime;

    /**
     * 保质期（天）
     */
    @TableField(value = "shelf_life_day")
    private Integer shelfLifeDay;

    /**
     * 计量单位: 斤/箱/件
     */
    private String unit;

    /**
     * 售价
     * ⭐️ 关键点 3：凡是涉及到金额的，绝对不能用 Double，必须用 BigDecimal
     */
    private BigDecimal price;

    /**
     * 划线价（原价）
     */
    private BigDecimal originPrice;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 累计销量
     */
    private Integer sales;

    /**
     * 乐观锁版本号
     * ⭐️ 关键点 4：配合配置类中的 OptimisticLockerInnerInterceptor 插件使用
     */
    @Version
    private Integer version;

    /**
     * 富文本详情
     */
    private String detail;

    /**
     * 状态（0下架 1上架）
     */
    private Integer status;

    /**
     * 审核状态（0待审 1通过 2驳回）
     */
    private Integer auditStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除（0:未删除 1:已删除）
     * ⭐️ 关键点 6：逻辑删除注解，查询时会自动加上 is_deleted = 0，删除时变成 UPDATE
     */
    @TableLogic
    private Integer deleted;
}
