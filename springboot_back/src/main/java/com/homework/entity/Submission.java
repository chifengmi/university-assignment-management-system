package com.homework.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 提交记录实体
 */
@Data
public class Submission {

    private Long id;
    private Long homeworkId;
    private Long studentId;
    private String studentName;    // 非数据库字段，联表查询用
    private String studentNo;      // 非数据库字段
    private String homeworkTitle;  // 非数据库字段，联表查询用
    private String courseName;     // 非数据库字段，联表查询用
    private String content;
    private String attachmentUrl;
    private String fileName;
    private LocalDateTime submitTime;
    /** 0-正常提交, 1-逾期提交 */
    private Integer lateSubmit;
    /**
     * 状态: 0-已撤回, 1-待批改, 2-已批改
     */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
