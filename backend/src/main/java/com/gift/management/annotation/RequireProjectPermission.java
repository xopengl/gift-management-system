package com.gift.management.annotation;

import java.lang.annotation.*;

/**
 * 项目权限注解
 * 用于标注需要项目权限验证的方法
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireProjectPermission {

    /**
     * 是否需要项目管理员权限
     */
    boolean requireAdmin() default false;

    /**
     * 项目ID参数名
     */
    String projectIdParam() default "projectId";

    /**
     * 权限描述
     */
    String description() default "";
}
