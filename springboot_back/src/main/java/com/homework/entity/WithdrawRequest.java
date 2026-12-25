package com.homework.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 退课申请实体
 * 学生申请退课 → 教师/管理员审批
 * 状态: 0=待审批, 1=已同意, 2=已拒绝
 */
@Data
public class WithdrawRequest {
    private Long id;
    private Long courseId;
    private String courseName;    // 联表查询
    private Long studentId;
    private String studentName;   // 联表查询
    private String studentNo;     // 联表查询
    private String reason;
    private Integer status;
    private Long reviewerId;
    private String reviewerName;  // 联表查询
    private String reviewComment;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
