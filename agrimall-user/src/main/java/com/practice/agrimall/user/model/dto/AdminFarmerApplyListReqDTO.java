package com.practice.agrimall.user.model.dto;

import com.practice.agrimall.common.model.PageReqDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/8
 * @Version: v1.0.0
 * @Description: 管理员查询入驻申请列表入参
 **/
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminFarmerApplyListReqDTO extends PageReqDTO {

    /** 审核状态：0待审 1通过 2驳回。不传默认查待审 */
    @Min(value = 0, message = "状态参数不合法")
    @Max(value = 2, message = "状态参数不合法")
    private Integer status = 0;
}
