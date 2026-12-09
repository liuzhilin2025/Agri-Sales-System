package com.practice.agrimall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description: 店铺状态枚举
 **/
@Getter
@AllArgsConstructor
public enum ShopStatusEnum {
    /**
     * 停业
     */
    CLOSED(0, "停业"),
    /**
     * 营业
     */
    OPEN(1, "营业");

    // 状态值
    private final Integer code;
    // 状态描述
    private final String description;
}
