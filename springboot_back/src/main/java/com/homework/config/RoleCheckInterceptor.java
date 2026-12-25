package com.homework.config;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 角色权限校验拦截器
 *
 * 在 JwtAuthInterceptor 之后执行，读取 @RequireRole 注解并校验当前用户角色。
 * - 未标注 @RequireRole 的方法：直接放行（任何已认证用户可访问）
 * - 标注了 @RequireRole 的方法：仅当用户角色在允许列表中时放行，否则返回 1004 错误
 */
@Component
public class RoleCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 非Controller方法（如静态资源）直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);

        // 未标注注解的方法：默认放行
        if (requireRole == null) {
            return true;
        }

        // 获取当前用户角色
        Integer role = (Integer) request.getAttribute("currentUserRole");
        if (role == null) {
            writeErrorResponse(response, 1004, "未登录，无权限访问");
            return false;
        }

        // 校验角色是否在允许列表中
        int[] allowedRoles = requireRole.value();
        for (int allowed : allowedRoles) {
            if (role == allowed) {
                return true;
            }
        }

        writeErrorResponse(response, 1004, "权限不足，无法访问该接口");
        return false;
    }

    private void writeErrorResponse(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        String json = "{\"code\":" + code + ",\"message\":\"" + message.replace("\"", "\\\"") + "\",\"data\":null}";
        response.getWriter().write(json);
    }
}
