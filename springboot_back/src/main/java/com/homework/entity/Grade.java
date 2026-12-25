package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 批改成绩实体
 * 对应hw_grade表
 */
@Data
public class Grade {

    private Long id;
    private Long submissionId;
    private Long homeworkId;
    private Long studentId;
    private String studentName;    // 非数据库字段
    private String studentNo;      // 非数据库字段
    private Long teacherId;
    private String teacherName;    // 非数据库字段
    private String homeworkTitle;  // 非数据库字段，联表查询用
    private String courseName;     // 非数据库字段，联表查询用
    private BigDecimal score;
    private String comment;
    private LocalDateTime gradeTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
