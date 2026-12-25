package com.homework.common.annotation;

import java.lang.annotation.*;

/**
 * 角色权限校验注解
 *
 * 标记在 Controller 方法上，由 RoleCheckInterceptor 拦截校验。
 * 未标记的方法：任何已认证用户均可访问。
 *
 * 用法示例：
 *   @RequireRole(0)                  // 仅管理员
 *   @RequireRole({0, 1})             // 管理员或教师
 *   @RequireRole(2)                  // 仅学生
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /**
     * 允许访问的角色值列表
     * 0=管理员, 1=教师, 2=学生
     */
    int[] value() default {};
}
