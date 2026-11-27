package com.practice.agrimall.user.service;

import com.practice.agrimall.user.model.LoginUserReqVO;
import com.practice.agrimall.user.model.LoginUserRspVO;
import com.practice.agrimall.user.model.RegisterUserReqVO;
import com.practice.agrimall.user.model.SendVerifyCodeReqVO;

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
    void sendVerifyCode(SendVerifyCodeReqVO vo);

    /**
     * 退出登录
     */
    void logout();
}
