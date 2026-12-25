package com.homework.config;

import com.homework.common.utils.JwtUtils;
import com.homework.common.dto.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 * 拦截所有需要登录的请求，验证Token有效性，并将用户信息存入请求属性
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || token.isEmpty()) {
            writeErrorResponse(response, 1003, "未登录或登录已过期");
            return false;
        }

        try {
            // 验证token是否过期
            if (jwtUtils.isTokenExpired(token)) {
                writeErrorResponse(response, 1003, "登录已过期，请重新登录");
                return false;
            }

            // 将用户信息存入request属性，供Controller使用
            Long userId = jwtUtils.getUserId(token);
            String username = jwtUtils.getUsername(token);
            Integer role = jwtUtils.getRole(token);

            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUsername", username);
            request.setAttribute("currentUserRole", role);

            return true;
        } catch (Exception e) {
            writeErrorResponse(response, 1003, "无效的登录凭证");
            return false;
        }
    }

    private void writeErrorResponse(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");

        Result result = Result.error(code, message);
        String json = """
                {"code":%d,"message":"%s","data":null}
                """.formatted(code, message.replace("\"", "\\\""));
        response.getWriter().write(json);
    }
}
