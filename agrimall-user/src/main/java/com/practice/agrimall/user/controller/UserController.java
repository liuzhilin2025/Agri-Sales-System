package com.practice.agrimall.user.controller;

import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.user.model.LoginUserReqVO;
import com.practice.agrimall.user.model.LoginUserRspVO;
import com.practice.agrimall.user.model.RegisterUserReqVO;
import com.practice.agrimall.user.model.SendVerifyCodeReqVO;
import com.practice.agrimall.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description:
 **/
@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @PostMapping("/register")
    @ApiOperationLog(description = "注册用户")
    public Result<Void> registerUser(@Valid @RequestBody RegisterUserReqVO vo) {
        userService.registerUser(vo);
        return Result.success();
    }

    @PostMapping("/login")
    @ApiOperationLog(description = "登录用户")
    public Result<LoginUserRspVO> loginUser(@Valid @RequestBody LoginUserReqVO vo) {
        return Result.success(userService.loginUser(vo));
    }

    /**
     * 发送验证码
     */
    @PostMapping("/code/send")
    @ApiOperationLog(description = "发送验证码")
    public Result<Void> sendVerifyCode(@Valid @RequestBody SendVerifyCodeReqVO vo) {
        userService.sendVerifyCode(vo);
        return Result.success();
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    @ApiOperationLog(description = "退出登录")
    public Result<Void> logout() {
        userService.logout();
        return Result.success();
    }
}
