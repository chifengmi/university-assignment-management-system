-- ============================================================
-- 高校课程作业提交与批改管理系统 - 数据库初始化脚本
-- MySQL 8.0+
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS `homework_system`;
CREATE DATABASE IF NOT EXISTS `homework_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `homework_system`;

-- -----------------------------------------------------------
-- 1. 用户表 (sys_user)
-- 存储学生、教师、管理员三种角色用户
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '登录用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `student_no` VARCHAR(20) DEFAULT NULL COMMENT '学号(学生角色必填)',
    `role` TINYINT NOT NULL DEFAULT 2 COMMENT '角色: 0-管理员, 1-教师, 2-学生',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信息表';

-- -----------------------------------------------------------
-- 2. 课程表 (sys_course)
-- 教师创建的课程，关联教师和学生
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_course`;
CREATE TABLE `sys_course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '课程主键ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `course_code` VARCHAR(30) DEFAULT NULL COMMENT '课程编号',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '课程描述',
    `teacher_id` BIGINT NOT NULL COMMENT '任课教师ID(关联sys_user)',
    `class_name` VARCHAR(100) DEFAULT NULL COMMENT '班级名称',
    `semester` VARCHAR(30) DEFAULT NULL COMMENT '学期,如2025-2026-2',
    `max_students` INT DEFAULT 0 COMMENT '最大学生数,0表示不限制',
    `student_count` INT NOT NULL DEFAULT 0 COMMENT '当前已选课学生数',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-已结课, 1-进行中',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_code` (`course_code`),
    KEY `idx_teacher_id` (`teacher_id`),
    CONSTRAINT `fk_course_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程信息表';

-- -----------------------------------------------------------
-- 3. 选课关系表 (sys_course_student)
-- 学生与课程的多对多选课关系
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_course_student`;
CREATE TABLE `sys_course_student` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `course_id` BIGINT NOT NULL COMMENT '课程ID',
    `student_id` BIGINT NOT NULL COMMENT '学生用户ID',
    `selected_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_course_student` (`course_id`, `student_id`),
    KEY `idx_student_id` (`student_id`),
    CONSTRAINT `fk_cs_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_cs_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生选课关系表';

-- -----------------------------------------------------------
-- 4. 作业表 (hw_homework)
-- 教师发布的作业，包含截止时间、状态等
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `hw_homework`;
CREATE TABLE `hw_homework` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '作业主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '作业标题',
    `description` TEXT COMMENT '作业详细描述/要求',
    `course_id` BIGINT NOT NULL COMMENT '所属课程ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布人ID(教师)',
    `deadline` DATETIME NOT NULL COMMENT '提交截止时间',
    `total_score` INT NOT NULL DEFAULT 100 COMMENT '作业满分',
    `submit_count` INT NOT NULL DEFAULT 0 COMMENT '已提交人数',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '作业状态: 0-未发布, 1-已发布(进行中), 2-已截止, 3-已归档',
    `publish_time` DATETIME DEFAULT NULL COMMENT '实际发布时间',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_publisher_id` (`publisher_id`),
    KEY `idx_status_deadline` (`status`, `deadline`),
    CONSTRAINT `fk_hw_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_hw_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业信息表';

-- -----------------------------------------------------------
-- 5. 作业提交记录表 (hw_submission)
-- 学生提交的作业内容
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `hw_submission`;
CREATE TABLE `hw_submission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提交记录主键ID',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID',
    `student_id` BIGINT NOT NULL COMMENT '提交学生ID',
    `content` TEXT COMMENT '作业文本内容',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件文件URL',
    `file_name` VARCHAR(200) DEFAULT NULL COMMENT '原始文件名',
    `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `late_submit` TINYINT NOT NULL DEFAULT 0 COMMENT '是否逾期提交: 0-正常, 1-逾期',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-已撤回, 1-待批改, 2-已批改',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_hw_student` (`homework_id`, `student_id`) COMMENT '联合唯一约束: 每个学生对每份作业只能提交一次',
    KEY `idx_homework_id` (`homework_id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_sub_homework` FOREIGN KEY (`homework_id`) REFERENCES `hw_homework` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_sub_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业提交记录表';

-- -----------------------------------------------------------
-- 7. 课程公告表 (sys_announcement)
-- 教师可在课程内发布公告
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_announcement`;
CREATE TABLE `sys_announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `course_id` BIGINT NOT NULL COMMENT '所属课程ID',
    `publisher_id` BIGINT NOT NULL COMMENT '发布者ID',
    `title` VARCHAR(200) NOT NULL COMMENT '公告标题',
    `content` TEXT COMMENT '公告内容',
    `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_course_id` (`course_id`),
    CONSTRAINT `fk_announcement_course` FOREIGN KEY (`course_id`) REFERENCES `sys_course` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_announcement_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程公告表';

-- -----------------------------------------------------------
-- 8. 退课申请表 (sys_withdraw_request)
-- 学生申请退课，需教师或管理员审批
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_withdraw_request`;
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退课申请表';

-- -----------------------------------------------------------
-- 6. 批改成绩表 (hw_grade)
-- 教师批改后的成绩和评语
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `hw_grade`;
CREATE TABLE `hw_grade` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '批改记录主键ID',
    `submission_id` BIGINT NOT NULL COMMENT '提交记录ID(一对一关联)',
    `homework_id` BIGINT NOT NULL COMMENT '作业ID(冗余字段,方便统计查询)',
    `student_id` BIGINT NOT NULL COMMENT '学生ID(冗余字段)',
    `teacher_id` BIGINT NOT NULL COMMENT '批改教师ID',
    `score` DECIMAL(5,1) NOT NULL COMMENT '得分',
    `comment` TEXT COMMENT '教师评语',
    `grade_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '批改时间',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_submission` (`submission_id`) COMMENT '每条提交只能有一条批改记录',
    KEY `idx_homework_id` (`homework_id`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    CONSTRAINT `fk_grade_submission` FOREIGN KEY (`submission_id`) REFERENCES `hw_submission` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_grade_homework` FOREIGN KEY (`homework_id`) REFERENCES `hw_homework` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_grade_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_grade_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='作业批改成绩表';

-- ============================================================
-- 初始数据插入
-- ============================================================

-- 管理员账号 (密码: admin123)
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

-- 插入课程数据
INSERT INTO `sys_course` (`course_name`, `course_code`, `description`, `teacher_id`, `class_name`, `semester`, `student_count`, `status`) VALUES
('Java程序设计', 'CS301', '面向对象编程基础、集合框架、IO流、多线程、网络编程', 2, '软件工程2301班', '2025-2026-2', 5, 1),
('数据结构与算法', 'CS201', '线性表、树、图、排序算法、查找算法', 2, '软件工程2301班', '2025-2026-2', 5, 1),
('数据库原理', 'CS305', '关系代数、SQL语言、规范化理论、事务管理', 3, '软件工程2301班', '2025-2026-2', 3, 1);

-- 插入选课数据
INSERT INTO `sys_course_student` (`course_id`, `student_id`) VALUES
(1, 4), (1, 5), (1, 6), (1, 7), (1, 8),   -- Java程序设计: 全部学生
(2, 4), (2, 5), (2, 6), (2, 7), (2, 8),   -- 数据结构: 全部学生
(3, 4), (3, 5), (3, 6);                    -- 数据库原理: 前3个学生

-- 插入作业数据
INSERT INTO `hw_homework` (`title`, `description`, `course_id`, `publisher_id`, `deadline`, `total_score`, `submit_count`, `status`, `publish_time`) VALUES
('第一次实验：Hello World与变量类型', '1. 编写一个Java程序输出Hello World\n2. 练习基本数据类型的声明和赋值\n3. 完成实验报告并提交代码截图', 1, 2, '2026-06-25 23:59:59', 100, 3, 1, NOW()),
('第二次实验：面向对象编程', '1. 设计一个Student类\n2. 包含属性：姓名、年龄、学号\n3. 实现构造方法、getter/setter方法、toString方法', 1, 2, '2026-07-05 23:59:59', 100, 0, 1, NOW()),
('期中项目：学生管理系统', '使用Java Swing开发一个简单的学生管理系统，包含增删改查功能', 1, 2, '2026-07-15 23:59:59', 100, 0, 0, NULL),
('链表实现与应用', '1. 手写实现单链表数据结构\n2. 实现增删改查操作\n3. 实现链表反转算法', 2, 2, '2026-07-08 23:59:59', 100, 1, 1, NOW()),
('SQL综合练习', '完成以下SQL练习：\n1. 多表连接查询\n2. 子查询\n3. 分组聚合查询\n4. 窗口函数应用', 3, 3, '2026-06-28 23:59:59', 100, 0, 1, NOW());

-- 插入提交记录示例
INSERT INTO `hw_submission` (`homework_id`, `student_id`, `content`, `submit_time`, `late_submit`, `status`) VALUES
(1, 4, '已完成第一次实验，包含三个程序的源码和运行截图。详见附件。', NOW(), 0, 2),
(1, 5, '实验一完成。实现了HelloWorld.java、VariableTest.java和TypeConversion.java三个程序。', DATE_SUB(NOW(), INTERVAL 2 HOUR), 0, 2),
(1, 6, '完成了所有要求的实验内容，附加了思考题的解答。', DATE_SUB(NOW(), INTERVAL 1 DAY), 0, 1),
(4, 5, '单链表实现完成，包括头插法、尾插法、删除节点、反转链表等功能。', NOW(), 0, 1);

-- 插入批改成绩示例
INSERT INTO `hw_grade` (`submission_id`, `homework_id`, `student_id`, `teacher_id`, `score`, `comment`, `grade_time`) VALUES
(1, 1, 4, 2, 92.0, '完成度很高，代码规范，注释清晰。运行结果正确，实验报告详尽。继续保持！', NOW()),
(2, 1, 5, 2, 85.0, '基本功能都实现了，但部分代码缺少注释。建议加强代码规范性。', DATE_SUB(NOW(), INTERVAL 1 HOUR));

-- 更新作业提交计数
UPDATE `hw_homework` SET `submit_count` = (SELECT COUNT(*) FROM `hw_submission` WHERE `homework_id` = `hw_homework`.`id` AND `status` != 0);

SET FOREIGN_KEY_CHECKS = 1;
