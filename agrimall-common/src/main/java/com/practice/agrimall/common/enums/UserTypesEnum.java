package com.practice.agrimall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum UserTypesEnum {

    CONSUMER(0, "消费者"),
    FARMER(1, "农户"),
    ADMIN(2, "管理员");

    // 类型值
    private final Integer code;
    // 类型描述
    private final String description;

    public static UserTypesEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElse(null);
    }

}
