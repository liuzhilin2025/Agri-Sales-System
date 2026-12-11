package com.practice.agrimall.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 订单触发事件枚举
 **/
@Getter
@AllArgsConstructor
public enum OrderEventEnum {

    PAY(1, "支付"),
    SHIP(2, "发货"),
    RECEIVE(3, "确认收货"),
    CANCEL(4, "取消订单"),
    APPLY_REFUND(5, "申请退款"),
    REFUND_SUCCESS(6, "退款成功"),
    REFUND_FAIL(7, "退款失败"),
    ;

    private final Integer code;
    private final String description;
}
