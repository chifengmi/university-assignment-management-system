package com.homework.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 课程公告实体
 */
@Data
public class Announcement {
    private Long id;
    private Long courseId;
    private String courseName;   // 联表查询
    private Long publisherId;
    private String publisherName; // 联表查询
    private String title;
    private String content;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
}