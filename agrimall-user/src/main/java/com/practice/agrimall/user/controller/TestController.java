package com.practice.agrimall.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.enums.ResultCodeEnum;
import com.practice.agrimall.common.exception.BizException;
import com.practice.agrimall.common.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description:
 **/
@RestController
@Slf4j
public class TestController {

    /**
     * 测试公共返参
     */
    @GetMapping("/test/response")
    @ApiOperationLog(description = "测试公共返参")
    public Result<String> testResponse(@RequestParam String name) {
        return Result.success("Hello, " + name + "!");
    }

    /**
     * 测试业务异常捕获
     */
    @GetMapping("/test/bizexception")
    @ApiOperationLog(description = "测试业务异常捕获")
    public Result<String> testBizException() {
        // 模拟抛出业务异常
        throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
    }

    /**
     * 测试系统异常捕获
     */
    @GetMapping("/test/sysexception")
    @ApiOperationLog(description = "测试系统异常捕获")
    public Result<String> testSysException() {
        int i = 1 / 0;
        return Result.success("不会走到这里");
    }

    /**
     * 测试是否真的登录了
     */
    @GetMapping("/test/isLogin")
    public Result<?> isLogin() {
        // 调用 SaToken 提供的方法，判断当前请求是否已登录
        boolean isLogin = StpUtil.isLogin();

        if (isLogin) {
            // 已登录，获取当前登录的用户 ID
            long loginId = StpUtil.getLoginIdAsLong();
            log.info("==> 当前已登录, userId: {}", loginId);
            return Result.success("当前登录用户 ID: " + loginId);
        } else {
            // 未登录
            return Result.success("当前未登录");
        }
    }
}
