package com.homework.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 课程实体类
 * 对应sys_course表
 */
@Data
public class Course {

    private Long id;
    private String courseName;
    private String courseCode;
    private String description;
    /** 任课教师ID */
    private Long teacherId;
    private String teacherName;   // 非数据库字段，用于联表查询返回
    private String className;
    private String semester;
    private Integer maxStudents;
    private Integer studentCount;
    /** 0-已结课, 1-进行中 */
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
