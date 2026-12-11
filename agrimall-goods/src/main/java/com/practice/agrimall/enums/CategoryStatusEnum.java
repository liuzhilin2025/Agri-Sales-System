package com.practice.agrimall.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum CategoryStatusEnum {
    ENABLE(1, "启用"),
    DISABLE(0, "禁用"),
    ;

    private final Integer code;
    private final String description;
}
