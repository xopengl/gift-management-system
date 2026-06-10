package com.gift.management.annotation;

import java.lang.annotation.*;

/**
 * 检查项目是否可编辑注解
 * 用于标记需要检查项目是否可编辑的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ProjectEditable {
    /**
     * 项目ID参数名
     */
    String projectIdParam() default "projectId";

    /**
     * 项目ID在请求体中的路径
     * 例如: "projectId" 或 "data.projectId"
     */
    String projectIdPath() default "";
}
