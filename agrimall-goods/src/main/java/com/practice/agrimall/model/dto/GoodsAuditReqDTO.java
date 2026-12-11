package com.practice.agrimall.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 商品审核入参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsAuditReqDTO {

    @NotNull(message = "审核结果不能为空")
    private Boolean pass;

    @Size(max = 255, message = "审核备注不能超过 255 个字符")
    private String remark;
}
