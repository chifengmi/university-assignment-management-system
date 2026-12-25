-- H2 数据库初始化脚本 (兼容 MySQL 语法模式)
-- 用于开发测试，无需安装 MySQL

-- 如果表已存在则删除（先删子表再删父表，确保外键依赖正确）
DROP TABLE IF EXISTS `sys_withdraw_request`;
DROP TABLE IF EXISTS `sys_announcement`;
DROP TABLE IF EXISTS `hw_grade`;
DROP TABLE IF EXISTS `hw_submission`;
DROP TABLE IF EXISTS `sys_course_student`;
DROP TABLE IF EXISTS `hw_homework`;
DROP TABLE IF EXISTS `sys_course`;
DROP TABLE IF EXISTS `sys_user`;

-- 用户表
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `student_no` VARCHAR(20) DEFAULT NULL COMMENT '学号(学生角色必填)',
    `role` INT NOT NULL DEFAULT 2 COMMENT '角色: 0-管理员, 1-教师, 2-学生',
    `gender` INT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE (`username`),
    UNIQUE (`student_no`)
);

-- 课程表
CREATE TABLE `sys_course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程主键ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `course_code` VARCHAR(30) DEFAULT NULL COMMENT '课程编号',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '课程描述',
    `teacher_id` BIGINT NOT NULL COMMENT '任课教师ID',
    `class_name` VARCHAR(100) DEFAULT NULL COMMENT '班级名称',
    `semester` VARCHAR(30) DEFAULT NULL COMMENT '学期',
    `max_students` INT DEFAULT 0 COMMENT '最大学生数',
    `student_count` INT NOT NULL DEFAULT 0 COMMENT '当前已选课学生数',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-已结课, 1-进行中',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE (`course_code`),
    CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`)
);

-- 选课关系表
CREATE TABLE `sys_course_student` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `student_id` BIGINT NOT NULL COMMENT '学生用户ID',
    `selected_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (`id`),
    UNIQUE (`course_id`, `student_id`),
    CONSTRAINT `fk_cs_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`),
    CONSTRAINT `fk_cs_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)
);

-- 作业表
CREATE TABLE `hw_homework` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作业主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `description` TEXT COMMENT '作业详细描述/要求',
    `course_id` BIGINT NOT NULL COMMENT '所属课程ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID',
    `deadline` DATETIME NOT NULL COMMENT '提交截止时间',
    `total_score` INT NOT NULL DEFAULT 100 COMMENT '作业满分',
    `submit_count` INT NOT NULL DEFAULT 0 COMMENT '已提交人数',
    `status` INT NOT NULL DEFAULT 0 COMMENT '作业状态: 0-未发布, 1-已发布, 2-已截止, 3-已归档',
    `publish_time` DATETIME DEFAULT NULL COMMENT '实际发布时间',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_hw_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`),
    CONSTRAINT `fk_hw_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`)
);

-- 作业提交记录表
CREATE TABLE `hw_submission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提交记录主键ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '提交学生ID',
    `content` TEXT COMMENT '作业文本内容',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件文件URL',
    `file_name` VARCHAR(200) DEFAULT NULL COMMENT '原始文件名',
    `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `late_submit` INT NOT NULL DEFAULT 0 COMMENT '是否逾期提交: 0-正常, 1-逾期',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 0-已撤回, 1-待批改, 2-已批改',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE (`homework_id`, `student_id`),
    CONSTRAINT `fk_sub_homework` FOREIGN KEY (`homework_id`) REFERENCES `hw_homework` (`id`),
    CONSTRAINT `fk_sub_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)
);

-- 批改成绩表
CREATE TABLE `hw_grade` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '批改记录主键ID',
    `submission_id` BIGINT NOT NULL COMMENT '提交记录ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID(冗余)',
    `student_id` BIGINT NOT NULL COMMENT '学生ID(冗余)',
    `teacher_id` BIGINT NOT NULL COMMENT '批改教师ID',
    `score` DECIMAL(5,1) NOT NULL COMMENT '得分',
    `comment` TEXT COMMENT '教师评语',
    `grade_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '批改时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE (`submission_id`),
    CONSTRAINT `fk_grade_submission` FOREIGN KEY (`submission_id`) REFERENCES `hw_submission` (`id`),
    CONSTRAINT `fk_grade_homework` FOREIGN KEY (`homework_id`) REFERENCES `hw_homework` (`id`),
    CONSTRAINT `fk_grade_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`),
    CONSTRAINT `fk_grade_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`)
);

-- 课程公告表
CREATE TABLE `sys_announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `course_id` BIGINT NOT NULL COMMENT '所属课程ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT COMMENT '公告内容',
    `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_announcement_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`),
    CONSTRAINT `fk_announcement_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`)
);

-- 退课申请表
CREATE TABLE `sys_withdraw_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `student_id` BIGINT NOT NULL COMMENT '申请学生ID',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '退课理由',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审批, 1-已同意, 2-已拒绝',
    `reviewer_id` BIGINT DEFAULT NULL COMMENT '审批人ID',
    `review_comment` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `reviewed_at` DATETIME DEFAULT NULL COMMENT '审批时间',
    PRIMARY KEY (`id`)
);

-- ============================================================
-- 插入初始数据
-- ============================================================

-- 管理员账号 (密码: admin123) BCrypt哈希
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `gender`, `status`) VALUES
('admin', '$2b$10$kDVPmUYelvQ.5wRj7t7AcOoBV0HGM7yDGR.j5rElOblzgIssoWZQ2', '系统管理员', 0, 1, 1);

-- 教师账号 (密码: teacher123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `gender`, `email`, `phone`, `status`) VALUES
('teacher01', '$2b$10$P0dHuxZIdd..ufMgeoXFPOK/HCdQNPn/FC/eJJp5P1wfMu06V9NQa', '张教授', 1, 1, 'zhang@edu.cn', '13800001001', 1),
('teacher02', '$2b$10$P0dHuxZIdd..ufMgeoXFPOK/HCdQNPn/FC/eJJp5P1wfMu06V9NQa', '李老师', 1, 2, 'li@edu.cn', '13800001002', 1);

-- 学生账号 (密码: student123)
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `student_no`, `role`, `gender`, `email`, `status`) VALUES
('student01', '$2b$10$W5Odz3iJNlZENKsmrj5/UeDZXhUVBVKXBmMuuPaoSA7yPk3SxiZWa', '王明', '2024001', 2, 1, 'wangming@stu.edu.cn', 1),
('student02', '$2b$10$W5Odz3iJNlZENKsmrj5/UeDZXhUVBVKXBmMuuPaoSA7yPk3SxiZWa', '李华', '2024002', 2, 1, 'lihua@stu.edu.cn', 1),
('student03', '$2b$10$W5Odz3iJNlZENKsmrj5/UeDZXhUVBVKXBmMuuPaoSA7yPk3SxiZWa', '张三', '2024003', 2, 1, 'zhangsan@stu.edu.cn', 1),
('student04', '$2b$10$W5Odz3iJNlZENKsmrj5/UeDZXhUVBVKXBmMuuPaoSA7yPk3SxiZWa', '赵芳', '2024004', 2, 2, 'zhaofang@stu.edu.cn', 1),
('student05', '$2b$10$W5Odz3iJNlZENKsmrj5/UeDZXhUVBVKXBmMuuPaoSA7yPk3SxiZWa', '陈伟', '2024005', 2, 1, 'chenwei@stu.edu.cn', 1);

-- 课程数据
INSERT INTO `sys_course` (`course_name`, `course_code`, `description`, `teacher_id`, `class_name`, `semester`, `student_count`, `status`) VALUES
('Java程序设计', 'CS301', '面向对象编程基础', 2, '软件工程2301班', '2025-2026-2', 5, 1),
('数据结构与算法', 'CS201', '线性表、树、图、排序算法', 2, '软件工程2301班', '2025-2026-2', 5, 1),
('数据库原理', 'CS305', '关系代数、SQL语言、事务管理', 3, '软件工程2301班', '2025-2026-2', 3, 1);

-- 选课数据
INSERT INTO `sys_course_student` (`course_id`, `student_id`) VALUES
(1, 4), (1, 5), (1, 6), (1, 7), (1, 8),
(2, 4), (2, 5), (2, 6), (2, 7), (2, 8),
(3, 4), (3, 5), (3, 6);

-- 作业数据
INSERT INTO `hw_homework` (`title`, `description`, `course_id`, `publisher_id`, `deadline`, `total_score`, `submit_count`, `status`, `publish_time`) VALUES
('第一次实验：Hello World', '编写一个Java程序输出Hello World', 1, 2, '2026-06-25 23:59:59', 100, 3, 1, CURRENT_TIMESTAMP),
('第二次实验：面向对象编程', '设计一个Student类', 1, 2, '2026-07-05 23:59:59', 100, 0, 1, CURRENT_TIMESTAMP);

-- 提交记录
INSERT INTO `hw_submission` (`homework_id`, `student_id`, `content`, `submit_time`, `late_submit`, `status`) VALUES
(1, 4, '已完成第一次实验', CURRENT_TIMESTAMP, 0, 2),
(1, 5, '实验一完成', CURRENT_TIMESTAMP, 0, 2);

-- 批改成绩
INSERT INTO `hw_grade` (`submission_id`, `homework_id`, `student_id`, `teacher_id`, `score`, `comment`, `grade_time`) VALUES
(1, 1, 4, 2, 92.0, '完成度很高', CURRENT_TIMESTAMP),
(2, 1, 5, 2, 85.0, '基本功能都实现了', CURRENT_TIMESTAMP);

-- 公告数据
INSERT INTO `sys_announcement` (`course_id`, `publisher_id`, `title`, `content`) VALUES
(1, 2, '第一次实验提交提醒', '请大家按时提交第一次实验作业，截止时间为6月25日23:59。');
