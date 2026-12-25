package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作业实体类
 * 对应hw_homework表
 */
@Data
public class Homework {

    private Long id;
    private String title;
    private String description;
    private Long courseId;
    private String courseName;     // 非数据库字段，联表查询用
    private Long publisherId;
    private String publisherName;  // 非数据库字段，联表查询用
    private LocalDateTime deadline;
    private Integer totalScore;
    private Integer submitCount;
    /**
     * 状态: 0-未发布, 1-已发布(进行中), 2-已截止, 3-已归档
     */
    private Integer status;
    private LocalDateTime publishTime;
    private String attachmentUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
