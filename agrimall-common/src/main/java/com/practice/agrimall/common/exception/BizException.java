package com.practice.agrimall.common.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: 业务异常
 *
 **/
@Getter
@Setter
// RuntimeException 是非检查异常，这样在业务代码中抛出异常时不需要到处写 throws BizException
public class BizException extends RuntimeException {
    // 异常码
    private String errorCode;
    // 错误信息
    private String errorMessage;

    // 传入实现了 BaseExceptionInterface接口的对象（比如 ResultCodeEnum 枚举），自动从中提取错误码和错误信息。
    public BizException(BaseExceptionInterface baseExceptionInterface) {
        this.errorCode = baseExceptionInterface.getErrorCode();
        this.errorMessage = baseExceptionInterface.getErrorMessage();
    }
}
