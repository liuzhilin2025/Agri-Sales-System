package com.practice.agrimall.user.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/8
 * @Version: v1.0.0
 * @Description: 审核入驻申请入参
 **/
@Data
public class AuditApplyReqDTO {

    /** true=通过，false=驳回 */
    @NotNull(message = "审核结果不能为空")
    private Boolean pass;

    /** 驳回原因，pass=false时必填 */
    @Size(max = 200, message = "驳回原因最多 200 个字符")
    private String rejectReason;
}
