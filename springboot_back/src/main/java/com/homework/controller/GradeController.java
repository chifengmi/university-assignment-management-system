package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.entity.Course;
import com.homework.entity.Grade;
import com.homework.service.CourseService;
import com.homework.service.GradeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理与统计控制器
 * 包含批改打分 + 复杂统计查询接口
 */
@Slf4j
@RestController
@RequestMapping("/grade")
public class GradeController {

    @Autowired
    private GradeService gradeService;

    @Autowired
    private CourseService courseService;

    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    /** 批改打分 */
    @RequireRole({0, 1})
    @PostMapping("/grade")
    public Result grade(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long teacherId = (Long) request.getAttribute("currentUserId");
        Long submissionId = ((Number) body.get("submissionId")).longValue();
        BigDecimal score = new BigDecimal(body.get("score").toString());
        String comment = (String) body.getOrDefault("comment", "");

        gradeService.grade(teacherId, submissionId, score, comment);
        return Result.success("批改成功");
    }

    /** 查看某作业的全部成绩 */
    @GetMapping("/homework/{homeworkId}")
    public Result listByHomework(@PathVariable Long homeworkId) {
        return Result.success(gradeService.findByHomeworkId(homeworkId));
    }

    /** 学生的成绩列表 */
    @GetMapping("/student/{studentId}")
    public Result listByStudent(@PathVariable Long studentId) {
        return Result.success(gradeService.findByStudentId(studentId));
    }

    /** 我的成绩(当前登录学生) */
    @GetMapping("/my")
    public Result myGrades(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        return Result.success(gradeService.findByStudentId(studentId));
    }

    // ========== 统计接口 ==========

    /** 按课程统计 */
    @GetMapping("/stats/course")
    public Result courseStats(
            @RequestParam(required = false) Long courseId) {
        return Result.success(gradeService.statsByCourse(courseId));
    }

    /**
     * 按作业粒度统计提交情况 - 多表联查
     * GET /api/grade/stats/homework?courseId=1
     */
    @GetMapping("/stats/homework")
    public Result homeworkStats(
            @RequestParam(required = false) Long courseId) {
        return Result.success(gradeService.statsByHomework(courseId));
    }

    /**
     * 学生个人成绩汇总面板 - 五表关联
     * GET /api/grade/stats/student
     */
    @GetMapping("/stats/student")
    public Result studentSummary(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        return Result.success(gradeService.studentScoreSummary(studentId));
    }

    /**
     * 班级成绩排名 - 聚合排序
     * GET /api/grade/stats/ranking?courseId=1
     */
    @GetMapping("/stats/ranking")
    public Result ranking(
            @RequestParam(required = false) Long courseId) {
        return Result.success(gradeService.classRanking(courseId));
    }

    /**
     * 教师工作量统计
     * GET /api/grade/stats/workload
     */
    @GetMapping("/stats/workload")
    public Result workloadStats(HttpServletRequest request) {
        Long teacherId = (Long) request.getAttribute("currentUserId");
        return Result.success(gradeService.teacherWorkloadStats(teacherId));
    }

    /**
     * 成绩矩阵：学生×作业二维成绩表
     * GET /api/grade/matrix?courseId=1
     */
    @GetMapping("/matrix")
    public Result gradeMatrix(@RequestParam Long courseId) {
        return Result.success(gradeService.gradeMatrix(courseId));
    }

    /**
     * 导出成绩为Excel文件
     * GET /api/grade/export?courseId=1
     */
    @GetMapping("/export")
    public void exportExcel(@RequestParam Long courseId, HttpServletResponse response) {
        try {
            byte[] excelBytes = gradeService.exportGradeExcel(courseId);

            Course course = courseService.findById(courseId);
            String filename = (course != null ? course.getCourseName() : "成绩表") + ".xlsx";
            String encodedName = URLEncoder.encode(filename, "UTF-8").replace("+", "%20");

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
            response.getOutputStream().write(excelBytes);
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("导出成绩Excel失败", e);
            response.setStatus(500);
        }
    }
}
