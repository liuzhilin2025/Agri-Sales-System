package com.practice.agrimall.user.service;

import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.user.model.dto.AdminFarmerApplyListReqDTO;
import com.practice.agrimall.user.model.dto.AuditApplyReqDTO;
import com.practice.agrimall.user.model.dto.FarmerApplyReqDTO;
import com.practice.agrimall.user.model.vo.FarmerApplyListRspVO;
import com.practice.agrimall.user.model.vo.FarmerApplyRspVO;
import com.practice.agrimall.user.model.vo.FarmerStatusRspVO;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description:
 **/
public interface FarmerApplyService {

    /**
     * 提交/重新提交入驻申请
     */
    void submitApply(FarmerApplyReqDTO dto);

    /**
     * 查询当前登录用户的入驻申请
     *
     * @return 从未申请过返回 null
     */
    FarmerApplyRspVO getMyApply();

    /**
     * 查询当前用户的农户身份聚合状态
     */
    FarmerStatusRspVO getStatus();

    /**
     * 管理员分页查询入驻申请
     */
    PageRspVO<FarmerApplyListRspVO> pageApply(AdminFarmerApplyListReqDTO dto);

    /**
     * 管理员查看申请详情（身份证脱敏）
     */
    FarmerApplyRspVO getApplyDetail(Long id);

    /**
     * 管理员审核入驻申请
     *
     * @param id  申请 ID
     * @param dto 审核结果
     */
    void auditApply(Long id, AuditApplyReqDTO dto);
}
