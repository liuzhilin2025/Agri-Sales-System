package com.practice.agrimall.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description: 用户状态枚举
 **/
@Getter
@AllArgsConstructor
public enum UserStatusEnum {

    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    // 状态值
    private final Integer code;
    // 状态描述
    private final String description;

    public static UserStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElse(null);
    }
}
