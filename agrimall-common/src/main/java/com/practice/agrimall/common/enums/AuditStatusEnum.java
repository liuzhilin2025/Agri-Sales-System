package com.practice.agrimall.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/2
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum AuditStatusEnum {

    PENDING (0, "待审核"),
    APPROVED (1, "审核通过"),
    REJECTED (2, "审核拒绝"),
    ;

    // 状态值
    private final Integer code;
    // 状态描述
    private final String description;

    public static AuditStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst()
                .orElse(null);
    }
}
