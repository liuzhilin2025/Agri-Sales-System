package com.practice.agrimall.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: SaToken配置类
 **/
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 SaToken 拦截器，打开注解式鉴权功能
        registry.addInterceptor(new SaInterceptor(handle ->
                SaRouter.match("/**")
                        .notMatch(
                                // 登录注册
                                "/user/login", "/user/register", "/user/code/send",
                                // 忘记密码（必须匿名）
                                "/user/password/code/send",
                                "/user/password/code/verify",
                                "/user/password/reset",
                                // 公开浏览
                                "/goods/list", "/goods/*", "/category/**", "/trace/**",
                                // 调试接口，上线前删除 TestController
                                "/test/**"
                        )
                        .check(r -> StpUtil.checkLogin())
        )).addPathPatterns("/**");
    }
}
