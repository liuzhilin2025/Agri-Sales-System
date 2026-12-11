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
    RESET_PASSWORD_TOKEN_INVALID("20020", "重置密码凭证已失效，请重新验证手机号"),
    ADDRESS_NOT_EXIST("30001", "收货地址不存在"),
    ADDRESS_LIMIT_EXCEEDED("30002", "收货地址数量已达上限"),

    // 农户入驻模块异常状态码
    ALREADY_FARMER("40001", "您已是农户，无需重复申请"),
    FARMER_APPLY_PENDING("40002", "您已有一条待审核申请，请耐心等待"),
    FARMER_APPLY_DUPLICATE("40003", "该身份证已被使用，请勿重复申请"),
    ID_CARD_INVALID("40004", "身份证号不合法"),
    FARMER_APPLY_NOT_EXIST("40005", "入驻申请不存在"),
    APPLY_ALREADY_HANDLED("40006", "该申请已被处理，请刷新后重试"),
    REJECT_REASON_EMPTY("40007", "请输入驳回原因，以便农户了解具体问题"),


    // 商品模块异常状态码
    GOODS_NOT_EXIST("50001", "商品不存在"),
    GOODS_NOT_BELONG_TO_YOU("50002", "商品不存在或不属于你的店铺"),
    GOODS_CATEGORY_INVALID("50003", "商品分类不存在或已禁用"),
    SHOP_NOT_OPEN("50004", "店铺未营业，暂时无法操作商品"),
    GOODS_NOT_APPROVED("50005", "商品未通过审核，不能上架"),
    GOODS_STATUS_CONFLICT("50006", "商品状态已变更，请刷新后重试"),
    GOODS_STOCK_EMPTY("50007", "库存为 0，不能上架"),
    GOODS_ON_SALE_CANNOT_DELETE("50008", "请先下架商品再删除"),
    GOODS_AUDIT_ALREADY_HANDLED("50009", "该商品已审核过，请刷新后重试"),
    GOODS_AUDIT_REMARK_EMPTY("50010", "请填写驳回原因，以便农户修改"),
    SHOP_NOT_EXIST("50011", "请先完成入驻并开通店铺"),
    ;

    // 异常码
    private final String errorCode;
    // 错误信息
    private final String errorMessage;
}
