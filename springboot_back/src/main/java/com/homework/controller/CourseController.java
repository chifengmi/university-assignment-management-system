package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.entity.Course;
import com.homework.entity.User;
import com.homework.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 课程管理控制器
 * 教师和管理员可操作
 */
@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /** 查询全部课程(管理员) */
    @GetMapping("/list")
    public Result list() { return Result.success(courseService.findAll()); }

    /** 我的课程(根据角色自动路由) */
    @GetMapping("/my")
    public Result myCourses(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Integer role = (Integer) request.getAttribute("currentUserRole");
        if (role == null || role == 0) {  // 管理员：查看全部课程
            return Result.success(courseService.findAll());
        } else if (role == 1) {  // 教师：查看自己教的课程
            return Result.success(courseService.findByTeacherId(userId));
        } else {  // 学生：查看已选课程
            return Result.success(courseService.findByStudentId(userId));
        }
    }

    // ========== 学生选课功能（必须在 /{id} 之前定义）==========

    /**
     * 获取可选课程列表（进行中的课程 + 标记当前学生是否已选）
     * GET /api/course/enrollable
     */
    @GetMapping("/enrollable")
    public Result enrollableCourses(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        List<Course> allCourses = courseService.findAll().stream()
                .filter(c -> c.getStatus() == 1)  // 仅进行中的课程
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for (Course c : allCourses) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", c.getId());
            item.put("courseName", c.getCourseName());
            item.put("courseCode", c.getCourseCode());
            item.put("teacherName", c.getTeacherName());
            item.put("className", c.getClassName());
            item.put("studentCount", c.getStudentCount());
            item.put("description", c.getDescription());
            item.put("enrolled", courseService.isEnrolled(c.getId(), userId));
            result.add(item);
        }
        return Result.success(result);
    }

    /**
     * 学生加入课程
     * POST /api/course/{id}/enroll
     */
    @PostMapping("/{id}/enroll")
    public Result enroll(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (courseService.isEnrolled(id, userId)) {
            return Result.error("你已加入该课程");
        }
        courseService.addStudentToCourse(id, userId);
        return Result.success("加入成功");
    }

    /**
     * 学生退出课程
     * DELETE /api/course/{id}/withdraw
     */
    @DeleteMapping("/{id}/withdraw")
    public Result withdraw(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (!courseService.isEnrolled(id, userId)) {
            return Result.error("你未加入该课程");
        }
        courseService.removeStudentFromCourse(id, userId);
        return Result.success("已退出课程");
    }

    /** 课程详情 */
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) { return Result.success(courseService.findById(id)); }

    /** 创建课程(教师/管理员) */
    @RequireRole({0, 1})
    @PostMapping
    public Result create(@RequestBody Course course, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Integer role = (Integer) request.getAttribute("currentUserRole");
        if (role != null && role == 0) {
            // 管理员：使用课程对象中指定的teacherId（前端选择的教师）
            if (course.getTeacherId() == null) {
                return Result.error("请选择任课教师");
            }
        } else {
            // 教师：自动设为自己
            course.setTeacherId(userId);
        }
        courseService.addCourse(course);
        return Result.success("创建成功");
    }

    /** 更新课程 */
    @RequireRole({0, 1})
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseService.updateCourse(course);
        return Result.success("更新成功");
    }

    /** 删除课程 */
    @RequireRole({0, 1})
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success("删除成功");
    }
}