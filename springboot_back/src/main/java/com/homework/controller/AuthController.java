package com.homework.controller;

import com.homework.common.dto.Result;
import com.homework.entity.User;
import com.homework.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 提供登录、注册、获取当前用户信息等接口（无需认证）
 */
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request) {
        Map<String, Object> data = authService.login(request.getUsername(), request.getPassword());
        return Result.success("登录成功", data);
    }

    /**
     * 学生注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        // 默认注册为学生角色
        if (user.getRole() == null) user.setRole(2);
        authService.register(user);
        return Result.success("注册成功");
    }

    /**
     * 获取当前登录用户信息
     * GET /api/auth/info (需要Token)
     */
    @GetMapping("/info")
    public Result getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        User user = authService.findById(userId);
        // 脱敏处理
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 忘记密码 - 重置密码（无需登录态）
     * POST /api/auth/reset-password
     */
    @PostMapping("/reset-password")
    public Result resetPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String newPassword = body.get("newPassword");
        String confirmPassword = body.get("confirmPassword");
        if (username == null || username.trim().isEmpty()) return Result.error("请输入用户名");
        if (newPassword == null || confirmPassword == null) return Result.error("请输入新密码");
        authService.resetPassword(username.trim(), newPassword, confirmPassword);
        return Result.success("密码重置成功");
    }
}

/** 登录请求DTO */
class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
