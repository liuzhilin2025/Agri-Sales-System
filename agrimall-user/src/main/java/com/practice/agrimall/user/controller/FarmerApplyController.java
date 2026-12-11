package com.practice.agrimall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.user.model.dto.AuditApplyReqDTO;
import com.practice.agrimall.user.model.dto.FarmerApplyReqDTO;
import com.practice.agrimall.user.model.vo.FarmerApplyRspVO;
import com.practice.agrimall.user.model.vo.FarmerStatusRspVO;
import com.practice.agrimall.user.service.FarmerApplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description:
 **/
@RestController
@RequestMapping("/farmer")
@Slf4j
@RequiredArgsConstructor
public class FarmerApplyController {

    private final FarmerApplyService farmerApplyService;

    /**
     * 提交/重新提交入驻申请
     */
    @PostMapping("/apply")
    @SaCheckLogin
    @ApiOperationLog(description = "提交农户入驻申请")
    public Result<Void> submitApply(@Valid @RequestBody FarmerApplyReqDTO dto) {
        farmerApplyService.submitApply(dto);
        return Result.success();
    }

    /**
     * 查询我的入驻申请
     */
    @GetMapping("/apply")
    @SaCheckLogin
    @ApiOperationLog(description = "查询我的农户入驻申请")
    public Result<FarmerApplyRspVO> getApply() {
        return Result.success(farmerApplyService.getMyApply());
    }

    /**
     * 查询农户身份聚合状态
     */
    @GetMapping("/status")
    @SaCheckLogin
    @ApiOperationLog(description = "查询农户身份聚合状态")
    public Result<FarmerStatusRspVO> getStatus() {
        return Result.success(farmerApplyService.getStatus());
    }

}
