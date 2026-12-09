package com.practice.agrimall.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.user.model.dto.*;
import com.practice.agrimall.user.model.vo.*;
import com.practice.agrimall.user.service.AddressService;
import com.practice.agrimall.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    private final AddressService addressService;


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
     * 只开放「注册」「登录」两种场景；换绑手机号必须走 /user/mobile/** 专用接口，
     * 因为那里才校验登录态与号码归属，通用入口放行换绑场景等于绕过这些校验。
     */
    @PostMapping("/code/send")
    @ApiOperationLog(description = "发送验证码")
    public Result<Void> sendVerifyCode(@Valid @RequestBody SendVerifyCodeReqDTO dto) {
        userService.sendVerifyCodeForScene(dto.getMobile(), dto.getType());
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

    /**
     * 查看个人资料
     */
    @GetMapping("/profile")
    @SaCheckLogin
    @ApiOperationLog(description = "查看个人资料")
    public Result<UserProfileRspVO> getProfile() {
        return Result.success(userService.getProfile());
    }

    /**
     * 修改个人资料（仅昵称、头像）
     */
    @PutMapping("/profile")
    @SaCheckLogin
    @ApiOperationLog(description = "修改个人资料")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileReqDTO dto) {
        userService.updateProfile(dto);
        return Result.success();
    }

    /**
     * 换绑手机号 · 第一步：给「旧手机号」发送验证码
     */
    @PostMapping("/mobile/old-code/send")
    @SaCheckLogin
    @ApiOperationLog(description = "换绑手机号-给旧号发验证码")
    public Result<Void> sendVerifyCodeToOldMobile() {
        userService.sendVerifyCodeToOldMobile();
        return Result.success();
    }

    /**
     * 换绑手机号 · 第二步：校验旧号验证码，换取一次性换绑令牌（5 分钟有效）
     */
    @PostMapping("/mobile/verify-old")
    @SaCheckLogin
    @ApiOperationLog(description = "换绑手机号-验证旧号验证码")
    public Result<String> verifyOldMobile(@RequestParam String code) {
        return Result.success(userService.verifyOldMobile(code));
    }

    /**
     * 换绑手机号 · 第三步：给「新手机号」发送验证码
     * 必须登录：否则任何人都能借这个接口给任意号码发短信（短信轰炸）
     */
    @PostMapping("/mobile/new-code/send")
    @SaCheckLogin
    @ApiOperationLog(description = "换绑手机号-给新号发验证码")
    public Result<Void> sendVerifyCodeToNewMobile(@RequestParam String mobile) {
        userService.sendVerifyCodeToNewMobile(mobile);
        return Result.success();
    }

    /**
     * 换绑手机号 · 第四步：提交新手机号 + 新号验证码 + 换绑令牌
     */
    @PostMapping("/mobile/update")
    @SaCheckLogin
    @ApiOperationLog(description = "换绑手机号-更新手机号")
    public Result<Void> updateMobile(@Valid @RequestBody UpdateMobileReqDTO dto) {
        userService.updateMobile(dto);
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PostMapping("/password")
    @SaCheckLogin
    @ApiOperationLog(description = "修改密码")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordReqDTO dto) {
        userService.updatePassword(dto);
        return Result.success();
    }

    /**
     * 发送验证码（重置密码）
     */
    @PostMapping("/password/code/send")
    @ApiOperationLog(description = "发送验证码（重置密码）")
    public Result<Void> sendResetPasswordCode(@RequestParam String mobile) {
        userService.sendResetPasswordCode(mobile);
        return Result.success();
    }

    /**
     * 校验重置密码的验证码
     */
    @PostMapping("/password/code/verify")
    @ApiOperationLog(description = "校验重置密码的验证码")
    public Result<String> verifyResetPasswordCode(@RequestParam String mobile, @RequestParam String code) {
        return Result.success(userService.verifyResetPasswordCode(mobile, code));
    }

    /**
     * 重置密码
     */
    @PostMapping("/password/reset")
    @ApiOperationLog(description = "重置密码")
    public Result<Void> resetPassword(@Valid @RequestBody ResetPasswordReqDTO dto) {
        userService.resetPassword(dto);
        return Result.success();
    }

    @GetMapping("/address/list")
    @SaCheckLogin
    @ApiOperationLog(description = "查询收货地址列表")
    public Result<List<AddressRspVO>> getAddressList() {
        return Result.success(addressService.listAddresses());
    }

    @PostMapping("/address/add")
    @SaCheckLogin
    @ApiOperationLog(description = "添加收货地址")
    public Result<AddressRspVO> addAddress(@Valid @RequestBody AddressReqDTO dto) {
        return Result.success(addressService.addAddress(dto));
    }

    @PutMapping("/address/{id}")
    @SaCheckLogin
    @ApiOperationLog(description = "修改收货地址")
    public Result<Void> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressReqDTO dto) {
        addressService.updateAddress(id, dto);
        return Result.success();
    }

    @DeleteMapping("/address/{id}")
    @SaCheckLogin
    @ApiOperationLog(description = "删除收货地址")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @PutMapping("/address/default")
    @SaCheckLogin
    @ApiOperationLog(description = "设置默认收货地址")
    public Result<Void> setDefaultAddress(@RequestParam Long id) {
        addressService.setDefaultAddress(id);
        return Result.success();
    }
}
