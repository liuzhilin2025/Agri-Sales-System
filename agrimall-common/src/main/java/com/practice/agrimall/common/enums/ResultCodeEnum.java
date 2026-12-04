package com.practice.agrimall.common.enums;

import com.practice.agrimall.common.exception.BaseExceptionInterface;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: 响应异常码
 **/
@Getter
@AllArgsConstructor
public enum ResultCodeEnum implements BaseExceptionInterface {

    // ----------- 通用异常状态码 -----------
    SYSTEM_ERROR("10000", "出错啦，后台小哥正在努力修复中..."),
    PARAM_NOT_VALID("10001", "参数错误"),
    FORBIDDEN("10002", "无权限访问"),

    // ----------- 业务异常状态码 -----------


    // 用户模块异常状态码
    USER_MOBILE_EXISTS("20001", "该手机号已注册"),
    USER_VERIFY_CODE_ERROR("20002", "验证码错误"),
    USERNAME_EXISTS("20003", "该用户名已被占用"),
    USER_TYPE_INVALID("20004", "用户类型不合法"),
    USER_PASSWORD_ERROR("20005", "密码错误"),
    USER_CONFIRM_PASSWORD_ERROR("20006", "两次输入的密码不一致"),
    USER_PASSWORD_SAME("20007", "新密码不能与旧密码相同"),
    USER_MOBILE_NOT_REGISTERED("20008", "该手机号未注册"),
    USER_STATUS_DISABLED("20009", "账号已被禁用，请联系管理员"),
    VERIFY_CODE_TYPE_ERROR("20010", "验证码类型错误"),
    VERIFY_CODE_SEND_TOO_FREQUENT("20011", "验证码发送过于频繁，请稍后再试"),
    VERIFY_CODE_DAILY_LIMIT_EXCEEDED("20012", "验证码每日发送次数已达上限，请明天再试"),
    LOGIN_FAIL_TOO_MANY("20013", "密码错误次数过多，请 30 分钟后再试"),
    UNAUTHORIZED("20014", "未登录，请先登录"),
    USER_LOGIN_CREDENTIAL_ERROR("20015", "手机号或密码错误"),
    USER_NOT_EXIST("20016", "用户不存在"),
    USER_MOBILE_SAME("20017", "新手机号不能与当前手机号相同"),
    MOBILE_CHANGE_TOKEN_INVALID("20018", "换绑凭证已失效，请重新验证原手机号"),
    MOBILE_CHANGE_TOO_FREQUENT("20019", "手机号换绑过于频繁，请明天再试"),

    // 商品模块异常状态码
    GOODS_NOT_EXIST("30001", "商品不存在"),
    ;

    // 异常码
    private final String errorCode;
    // 错误信息
    private final String errorMessage;
}
