package com.practice.agrimall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.user.model.dto.AdminFarmerApplyListReqDTO;
import com.practice.agrimall.user.model.dto.AuditApplyReqDTO;
import com.practice.agrimall.user.model.vo.FarmerApplyListRspVO;
import com.practice.agrimall.user.model.vo.FarmerApplyRspVO;
import com.practice.agrimall.user.service.FarmerApplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/8
 * @Version: v1.0.0
 * @Description:
 **/
@Slf4j
@RestController
@RequestMapping("/admin/farmer")
@RequiredArgsConstructor
public class AdminFarmerApplyController {

    private final FarmerApplyService farmerApplyService;

    /**
     * 分页查询入驻申请，默认只查待审
     */
    @GetMapping("/apply")
    @SaCheckLogin
    @ApiOperationLog(description = "管理员分页查询入驻申请")
    public Result<PageRspVO<FarmerApplyListRspVO>> pageApply(@Valid AdminFarmerApplyListReqDTO dto) {
        return Result.success(farmerApplyService.pageApply(dto));
    }

    /**
     * 查看申请详情
     */
    @GetMapping("/apply/{id}")
    @SaCheckLogin
    @ApiOperationLog(description = "管理员查看入驻申请详情")
    public Result<FarmerApplyRspVO> getApplyDetail(@PathVariable Long id) {
        return Result.success(farmerApplyService.getApplyDetail(id));
    }

    /**
     * 审核入驻申请
     */
    @PostMapping("/apply/{id}/audit")
    @SaCheckLogin
    @ApiOperationLog(description = "管理员审核入驻申请")
    public Result<Void> auditApply(@PathVariable Long id,
                                   @Valid @RequestBody AuditApplyReqDTO dto) {
        farmerApplyService.auditApply(id, dto);
        return Result.success();
    }
}
