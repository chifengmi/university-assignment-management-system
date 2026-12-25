package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.entity.Homework;
import com.homework.service.HomeworkService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业管理控制器
 * 教师发布/管理作业，学生查看作业列表
 */
@RestController
@RequestMapping("/homework")
public class HomeworkController {

    @Autowired
    private HomeworkService homeworkService;

    /** 作业详情 */
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        return Result.success(homeworkService.findById(id));
    }

    /** 按课程查看作业列表 */
    @GetMapping("/course/{courseId}")
    public Result listByCourse(@PathVariable Long courseId) {
        return Result.success(homeworkService.findByCourseId(courseId));
    }

    /** 教师发布的全部作业（管理员可见全部） */
    @GetMapping("/my")
    public Result myHomeworks(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Integer role = (Integer) request.getAttribute("currentUserRole");
        if (role != null && role == 0) {  // 管理员：查看全部作业
            return Result.success(homeworkService.findAll());
        }
        return Result.success(homeworkService.findByPublisherId(userId));
    }

    /** 学生可见的已发布作业列表 */
    @GetMapping("/student/list")
    public Result studentList(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        return Result.success(homeworkService.findPublishedForStudent(studentId));
    }

    // ========== 以下接口仅教师/管理员可调用 ==========

    /** 创建作业(保存为未发布状态) */
    @RequireRole({0, 1})
    @PostMapping
    public Result create(@RequestBody Homework homework, HttpServletRequest request) {
        Long publisherId = (Long) request.getAttribute("currentUserId");
        homeworkService.create(homework, publisherId);
        return Result.success("创建成功");
    }

    /** 更新作业 */
    @RequireRole({0, 1})
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody Homework homework) {
        homework.setId(id);
        homeworkService.update(homework);
        return Result.success("更新成功");
    }

    /** 发布作业(未发布→已发布) */
    @RequireRole({0, 1})
    @PutMapping("/{id}/publish")
    public Result publish(@PathVariable Long id) {
        homeworkService.publish(id);
        return Result.success("发布成功");
    }

    /** 截止作业(已发布→已截止) */
    @RequireRole({0, 1})
    @PutMapping("/{id}/close")
    public Result close(@PathVariable Long id) {
        homeworkService.close(id);
        return Result.success("已截止该作业");
    }

    /** 归档作业 */
    @RequireRole({0, 1})
    @PutMapping("/{id}/archive")
    public Result archive(@PathVariable Long id) {
        homeworkService.archive(id);
        return Result.success("归档成功");
    }

    /** 恢复归档作业(已归档→已截止) */
    @RequireRole({0, 1})
    @PutMapping("/{id}/restore")
    public Result restore(@PathVariable Long id) {
        homeworkService.restore(id);
        return Result.success("恢复成功");
    }
}
