package com.practice.agrimall.common.aspect;

import java.lang.annotation.*;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description:
 **/
@Retention(RetentionPolicy.RUNTIME) // 注解的保留策略为运行时保留
@Target(ElementType.METHOD) // 指定注解只能加在方法上，不能加在类、字段等上面
@Documented // 注解会被包含在 JavaDoc 中
public @interface ApiOperationLog {
    /**
     * API 功能描述
     *
     * @return
     */
    String description() default "";
}
