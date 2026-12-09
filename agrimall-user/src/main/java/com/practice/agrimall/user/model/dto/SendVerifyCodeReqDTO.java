package com.practice.agrimall.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/4
 * @Version: v1.0.0
 * @Description: 发送验证码入参（通用接口只允许 注册/登录 两种场景）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SendVerifyCodeReqDTO {

    /** 接收验证码的手机号 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    /** 验证码场景：1 注册、2 登录（3、4 为换绑场景，只能走 /user/mobile/** 专用接口） */
    @NotNull(message = "验证码类型不能为空")
    private Integer type;
}
