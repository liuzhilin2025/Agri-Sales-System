package com.practice.agrimall.user.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description: 农户身份聚合状态
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerStatusRspVO {

    /** 用户类型：CONSUMER / FARMER / ADMIN / UNKNOWN */
    private String userType;

    /** 入驻申请状态：null=从未申请，0=待审核，1=审核通过，2=审核驳回 */
    private Integer applyStatus;

    /** 店铺 ID，null 表示还没有店铺 */
    private Long shopId;

    /** 是否可以发布商品：农户 + 有店铺 */
    private Boolean canPublish;
}
