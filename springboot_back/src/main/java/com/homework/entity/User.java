package com.homework.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应sys_user表
 */
@Data
public class User {

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String studentNo;
    /** 0-管理员, 1-教师, 2-学生 */
    private Integer role;
    /** 0-未知, 1-男, 2-女 */
    private Integer gender;
    private String email;
    private String phone;
    private String avatar;
    /** 0-禁用, 1-正常 */
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
