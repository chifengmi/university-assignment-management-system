package com.homework.service;

import com.homework.common.exception.BusinessException;
import com.homework.common.exception.ErrorCode;
import com.homework.common.utils.JwtUtils;
import com.homework.entity.User;
import com.homework.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户认证服务
 * 负责: 登录、注册、用户信息管理
 */
@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户登录 - 验证密码并签发JWT令牌
     */
    public Map<String, Object> login(String username, String password) {
        // 1. 查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 2. 校验状态
        if (user.getStatus() == 0) {
            throw new BusinessException(1003, "账号已被禁用，请联系管理员");
        }

        // 3. 验证密码(BCrypt)
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        // 4. 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 5. 生成JWT Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>(6);
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("avatar", user.getAvatar());
        return result;
    }

    /**
     * 用户注册 - 学生/教师角色注册
     */
    public void register(User user) {
        // 1. 用户名查重
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(ErrorCode.USER_EXISTS);
        }

        // 2. 学号查重(学生角色)
        if (user.getRole() == 2 && user.getStudentNo() != null && !user.getStudentNo().isEmpty()) {
            User existByNo = userMapper.findByStudentNo(user.getStudentNo());
            if (existByNo != null) {
                throw new BusinessException(ErrorCode.STUDENT_NO_EXISTS);
            }
        }

        // 3. 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);  // 默认正常状态

        // 4. 插入数据库
        int rows = userMapper.insert(user);
        if (rows <= 0) {
            throw new BusinessException("注册失败");
        }
    }

    public User findById(Long userId) {
        return userMapper.findById(userId);
    }

    /** 查询全部用户(管理员用) */
    public java.util.List<User> findAll() {
        return userMapper.findAll();
    }

    /** 更新用户状态(启用/禁用) */
    public void updateStatus(Long userId, Integer status) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /** 更新用户角色（管理员专用，不支持修改为管理员） */
    public void updateRole(Long userId, Integer newRole) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getRole() == 0) {
            throw new BusinessException("不允许修改管理员角色");
        }
        if (newRole != 1 && newRole != 2) {
            throw new BusinessException("无效的角色");
        }
        user.setRole(newRole);
        userMapper.updateById(user);
    }

    /** 根据学号查找学生 */
    public User findByStudentNo(String studentNo) {
        return userMapper.findByStudentNo(studentNo);
    }

    /**
     * 重置密码（忘记密码功能）
     * 无需登录态，通过用户名验证身份后直接重置
     */
    public void resetPassword(String username, String newPassword, String confirmPassword) {
        // 1. 校验两次密码一致
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        // 2. 密码长度校验
        if (newPassword.length() < 6 || newPassword.length() > 32) {
            throw new BusinessException("密码长度需为6-32位");
        }
        // 3. 查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，无法重置密码");
        }
        // 4. 加密并更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }
}
