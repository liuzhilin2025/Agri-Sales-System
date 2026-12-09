package com.practice.agrimall.user.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/4
 * @Version: v1.0.0
 * @Description:
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResetPasswordReqDTO {

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @NotBlank(message = "重置凭证不能为空")
    private String token;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度必须在6-32位之间")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
