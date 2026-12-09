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
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description: 收货地址入参（新增和修改共用，id 走路径参数）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressReqDTO {

    @NotBlank(message = "收货人不能为空")
    @Size(max = 20, message = "收货人姓名最多 20 个字符")
    private String receiver;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @NotBlank(message = "省份不能为空")
    @Size(max = 20, message = "省份名称过长")
    private String province;

    @NotBlank(message = "城市不能为空")
    @Size(max = 20, message = "城市名称过长")
    private String city;

    @Size(max = 20, message = "区县名称过长")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址最多 200 个字符")
    private String detail;
}
