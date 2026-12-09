package com.practice.agrimall.user.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/8
 * @Version: v1.0.0
 * @Description: 入驻申请列表项（管理员视角，身份证已脱敏）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerApplyListRspVO {

    private Long id;

    private String realName;

    private String mobile;

    private String region;

    private String productScope;

    /** 身份证脱敏串 */
    private String idCardMask;

    /** 状态：PENDING / APPROVED / REJECTED */
    private String status;

    private LocalDateTime applyTime;
}
