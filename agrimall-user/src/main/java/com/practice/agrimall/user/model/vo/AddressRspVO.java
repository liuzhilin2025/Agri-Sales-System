package com.practice.agrimall.user.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description: 收货地址出参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressRspVO {

    private Long id;

    private String receiver;

    private String mobile;

    private String province;

    private String city;

    private String district;

    private String detail;

    /** 是否默认地址，用 Boolean 更直观，从实体的 Integer 转换 */
    private Boolean isDefault;

    private LocalDateTime createTime;
}
