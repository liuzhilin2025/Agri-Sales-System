package com.practice.agrimall.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/27
 * @Version: v1.0.0
 * @Description:
 **/
@Getter
@AllArgsConstructor
public enum VerifyCodeTypeEnum {

    REGISTER(1, "register", "注册"),
    LOGIN(2, "login", "登录"),
    CHANGE_MOBILE_OLD(3, "verify_oldMobile", "换绑旧手机号验证"),
    CHANGE_MOBILE_NEW(4, "verify_newMobile", "换绑新手机号验证"),
    RESET_PASSWORD(5, "reset_password", "重置密码");
    ;

    // 类型值
    private final Integer code;
    // 场景标识
    private final String purpose;
    // 类型描述
    private final String description;

    /**
     * 根据 code 获取枚举
     *
     * @param code
     * @return
     */
    public static VerifyCodeTypeEnum getByCode(Integer code) {
        for (VerifyCodeTypeEnum typeEnum : values()) {
            if (typeEnum.getCode().equals(code)) {
                return typeEnum;
            }
        }
        return null;
    }
}
