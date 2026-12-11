package com.practice.agrimall.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.practice.agrimall.common.enums.ResultCodeEnum;
import com.practice.agrimall.common.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Optional;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: 全局异常处理
 **/
@ControllerAdvice // 能够拦截所有 Controller 中抛出的异常
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获自定义业务异常
     *
     * @return
     */
    @ExceptionHandler({BizException.class}) // 指定只处理 BizException 异常
    @ResponseBody // 返回值会直接序列化成 JSON 写回响应体
    public Result<Object> handleBizException(HttpServletRequest request, BizException e) {
        // 浏览器发送的所有东西（URL 路径、请求方法 GET/POST、请求头 Header、Cookie、传过来的表单参数等）
        // 全都被封装在这个 HttpServletRequest 对象里
        log.warn("{} request fail, errorCode: {}, errorMessage: {}", request.getRequestURI(), e.getErrorCode(), e.getErrorMessage());
        return Result.fail(e);
    }

    /**
     * 捕获参数校验异常
     *
     * @return
     */
    @ExceptionHandler({MethodArgumentNotValidException.class}) // 指定只处理 MethodArgumentNotValidException 异常
    @ResponseBody
    public Result<Object> handleMethodArgumentNotValidException(HttpServletRequest request, MethodArgumentNotValidException e) {
        // 参数错误异常码
        String errorCode = ResultCodeEnum.PARAM_NOT_VALID.getErrorCode();

        // 获取 BindingResult，里面是所有不通过的字段错误
        BindingResult bindingResult = e.getBindingResult();

        StringBuilder sb = new StringBuilder();

        // Optional<T> 是容器对象，里面要么装着一个非 null 的值，要么什么都不装，避免空指针异常
        // 获取校验不通过的字段，并组合错误信息，格式为： email 邮箱格式不正确, 当前值: '123124qq.com';
        Optional.ofNullable(bindingResult.getFieldErrors()).ifPresent(errors -> {
            errors.forEach(error ->    // getFieldErrors() 返回的是所有校验不通过的字段错误列表
                    sb.append(error.getField()) // 字段名
                            .append(" ")
                            .append(error.getDefaultMessage()) // 注解上写的提示
                            .append(", 当前值: '")
                            .append(error.getRejectedValue()) // 用户实际传进来的错误值
                            .append("'; ")

            );
        });

        // 错误信息
        String errorMessage = sb.toString();

        // request.getRequestURI() 获取当前请求的路径
        log.warn("{} request error, errorCode: {}, errorMessage: {}", request.getRequestURI(), errorCode, errorMessage);

        return Result.fail(errorCode, errorMessage);
    }

    /**
     * 其他类型异常
     * @param request
     * @param e
     * @return
     */
    @ExceptionHandler({ Exception.class }) // 兜底捕获所有其他异常，比如空指针、数据库连接失败
    @ResponseBody
    public Result<Object> handleOtherException(HttpServletRequest request, Exception e) {
        log.error("{} request error, ", request.getRequestURI(), e);
        return Result.fail(ResultCodeEnum.SYSTEM_ERROR);
    }

    @ExceptionHandler(NotLoginException.class)
    @ResponseBody
    public Result<Object> handleNotLogin(HttpServletRequest request, NotLoginException e) {
        log.warn("{} 未登录, type: {}", request.getRequestURI(), e.getType());
        return Result.fail(ResultCodeEnum.UNAUTHORIZED);
    }


    /**
     * 角色 / 权限校验不通过
     */
    @ExceptionHandler({NotRoleException.class, NotPermissionException.class})
    @ResponseBody
    public Result<Object> handleNotPermission(HttpServletRequest request, Exception e) {
        log.warn("{} 鉴权失败, errorMessage: {}", request.getRequestURI(), e.getMessage());
        return Result.fail(ResultCodeEnum.FORBIDDEN);
    }
}
