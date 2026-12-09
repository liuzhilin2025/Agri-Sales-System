package com.practice.agrimall.user.service;

import com.practice.agrimall.user.enums.VerifyCodeTypeEnum;
import com.practice.agrimall.user.model.dto.ResetPasswordReqDTO;
import com.practice.agrimall.user.model.dto.UpdateMobileReqDTO;
import com.practice.agrimall.user.model.dto.UpdatePasswordReqDTO;
import com.practice.agrimall.user.model.dto.UpdateProfileReqDTO;
import com.practice.agrimall.user.model.vo.LoginUserReqVO;
import com.practice.agrimall.user.model.vo.LoginUserRspVO;
import com.practice.agrimall.user.model.vo.RegisterUserReqVO;
import com.practice.agrimall.user.model.vo.UserProfileRspVO;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/24
 * @Version: v1.0.0
 * @Description: 用户业务
 **/
public interface UserService {

    /**
     * 注册用户
     * @param registerUserReqVO 注册用户请求参数
     */
    void registerUser(RegisterUserReqVO registerUserReqVO);

    /**
     * 登录用户
     * @param loginUserReqVO 登录用户请求参数
     * @return 登录用户响应参数
     */
    LoginUserRspVO loginUser(LoginUserReqVO loginUserReqVO);

    /**
     * 发送验证码
     */
    void sendVerifyCode(String mobile, VerifyCodeTypeEnum type);

    /**
     * 通用发送验证码入口（只允许注册、登录两种场景）
     *
     * @param mobile   手机号
     * @param typeCode 验证码类型码
     */
    void sendVerifyCodeForScene(String mobile, Integer typeCode);

    /**
     * 退出登录
     */
    void logout();

    /**
     * 查看个人资料
     */
    UserProfileRspVO getProfile();

    /**
     * 修改个人资料
     */
    void updateProfile(UpdateProfileReqDTO dto);

    /**
     * 给旧手机号发送验证码
     */
    void sendVerifyCodeToOldMobile();

    /**
     * 校验旧手机号验证码，返回换绑令牌
     */
    String verifyOldMobile(String code);

    /**
     * 给新手机发送验证码
     */
    void sendVerifyCodeToNewMobile(String mobile);

    /**
     * 执行换绑手机号
     */
    void updateMobile(UpdateMobileReqDTO dto);

    /**
     * 修改密码
     */
    void updatePassword(UpdatePasswordReqDTO dto);

    /**
     * 发送验证码（重置密码）
     */
    void sendResetPasswordCode(String mobile);

    /**
     * 校验重置密码的验证码
     */
    String verifyResetPasswordCode(String mobile, String code);

    /**
     * 重置密码
     */
    void resetPassword(ResetPasswordReqDTO dto);
}
