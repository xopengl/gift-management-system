package com.gift.management.annotation;

import java.lang.annotation.*;

/**
 * 权限注解
 * 用于标注需要权限验证的方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 需要的权限编码
     */
    String[] value() default {};

    /**
     * 是否需要所有权限（默认只需满足一个）
     */
    boolean requireAll() default false;

    /**
     * 权限描述
     */
    String description() default "";
}
