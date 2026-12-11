package com.practice.agrimall.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 订单枚举状态
 **/
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    PENDING_PAYMENT(1, "待付款"),
    PENDING_SHIPMENT(2, "待发货"),
    PENDING_RECEIPT(3, "待收货"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消"),
    REFUNDING(6, "退款中"),
    REFUNDED(7, "已退款"),
    ;

    private final Integer code;
    private final String description;
}
