package com.practice.agrimall.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/2
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum GoodsStatusEnum {

    ON_SALE(1, "上架"),
    OFF_SALE(0, "下架"),
    ;

    // 状态值
    private final Integer code;
    // 状态描述
    private final String description;
}
