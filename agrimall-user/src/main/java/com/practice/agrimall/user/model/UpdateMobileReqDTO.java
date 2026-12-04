package com.practice.agrimall.user.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/27
 * @Version: v1.0.0
 * @Description: 修改手机号
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMobileReqDTO {

    /** 换绑令牌：由 /user/mobile/verify-old 下发，5 分钟内有效且仅可使用一次 */
    @NotBlank(message = "换绑令牌不能为空")
    private String token;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "验证码必须是6位数字")
    private String code;
}
