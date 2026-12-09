package com.practice.agrimall.user.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description: 农户入驻申请出参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerApplyRspVO {

    private Long id;

    private String realName;

    /** 身份证脱敏串，不解密 */
    private String idCardMask;

    private String mobile;

    private String region;

    private String productScope;

    private List<String> materialUrls;

    /** 状态：PENDING / APPROVED / REJECTED */
    private String status;

    /** 驳回原因，仅 REJECTED 时有值 */
    private String rejectReason;

    private LocalDateTime auditTime;

    private LocalDateTime applyTime;
}
