package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("sys_shop")
public class Shop {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String shopName;

    private String logo;

    /**
     * 店铺简介
     */
    private String intro;

    private String region;

    private String address;

    private Long mainCategory;

    private BigDecimal score;

    /**
     * 状态（0:停业 1:营业）
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
