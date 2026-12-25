package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.entity.User;
import com.homework.service.AuthService;
import com.homework.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 * 提供用户管理功能（仅管理员角色可访问）
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CourseService courseService;

    /**
     * 获取全部用户列表
     * GET /api/admin/users
     */
    @RequireRole(0)
    @GetMapping("/users")
    public Result listUsers(HttpServletRequest request) {
        List<User> users = authService.findAll();
        // 脱敏：清除密码
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    /**
     * 更新用户状态（启用/禁用）
     * PUT /api/admin/users/{id}/status
     */
    @RequireRole(0)
    @PutMapping("/users/{id}/status")
    public Result updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                      HttpServletRequest request) {
        Integer status = body.get("status");
        authService.updateStatus(id, status);
        return Result.success("操作成功");
    }

    /**
     * 更新用户角色（管理员专用）
     * PUT /api/admin/users/{id}/role
     */
    @RequireRole(0)
    @PutMapping("/users/{id}/role")
    public Result updateRole(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                      HttpServletRequest request) {
        Integer newRole = body.get("role");
        if (newRole == null || (newRole != 1 && newRole != 2)) {
            return Result.error(1001, "无效的角色值（仅支持 1-教师 2-学生）");
        }
        authService.updateRole(id, newRole);
        return Result.success("角色修改成功");
    }

    // ========== 课程学生管理 ==========

    /**
     * 查看课程已选学生
     * GET /api/admin/courses/{courseId}/students
     */
    @RequireRole({0, 1})
    @GetMapping("/courses/{courseId}/students")
    public Result getCourseStudents(@PathVariable Long courseId) {
        return Result.success(courseService.findStudentsByCourseId(courseId));
    }

    /**
     * 查询可选学生（未选此课的学生）
     * GET /api/admin/courses/{courseId}/available-students
     */
    @RequireRole({0, 1})
    @GetMapping("/courses/{courseId}/available-students")
    public Result getAvailableStudents(@PathVariable Long courseId) {
        return Result.success(courseService.findStudentsNotInCourse(courseId));
    }

    /**
     * 添加学生到课程
     * POST /api/admin/courses/{courseId}/students/{studentId}
     */
    @RequireRole({0, 1})
    @PostMapping("/courses/{courseId}/students/{studentId}")
    public Result addStudentToCourse(@PathVariable Long courseId, @PathVariable Long studentId) {
        courseService.addStudentToCourse(courseId, studentId);
        return Result.success("添加成功");
    }

    /**
     * 从课程移除学生
     * DELETE /api/admin/courses/{courseId}/students/{studentId}
     */
    @RequireRole({0, 1})
    @DeleteMapping("/courses/{courseId}/students/{studentId}")
    public Result removeStudentFromCourse(@PathVariable Long courseId, @PathVariable Long studentId) {
        courseService.removeStudentFromCourse(courseId, studentId);
        return Result.success("移除成功");
    }

    /**
     * 获取教师列表（用于选课创建时选择任课教师）
     * GET /api/admin/teachers
     */
    @RequireRole({0, 1})
    @GetMapping("/teachers")
    public Result listTeachers() {
        List<User> allUsers = authService.findAll();
        List<Map<String, Object>> teachers = new java.util.ArrayList<>();
        for (User u : allUsers) {
            if (u.getRole() == 1 && u.getStatus() == 1) {
                Map<String, Object> t = new HashMap<>();
                t.put("id", u.getId());
                t.put("realName", u.getRealName());
                t.put("username", u.getUsername());
                teachers.add(t);
            }
        }
        return Result.success(teachers);
    }

    /**
     * 批量导入学生到课程（Excel文件）
     * POST /api/admin/courses/{courseId}/import-students
     * Excel格式: 第1列学号, 第2列姓名（可选）
     */
    @RequireRole({0, 1})
    @PostMapping("/courses/{courseId}/import-students")
    public Result importStudents(@PathVariable Long courseId,
                                  @RequestParam("file") MultipartFile file) {
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(file.getInputStream())) {
            org.apache.poi.xssf.usermodel.XSSFSheet sheet = wb.getSheetAt(0);
            int success = 0, skip = 0;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                org.apache.poi.xssf.usermodel.XSSFRow row = sheet.getRow(i);
                if (row == null) continue;
                String studentNo = row.getCell(0) != null ? row.getCell(0).getStringCellValue().trim() : "";
                if (studentNo.isEmpty()) continue;

                // 根据学号查找学生
                User student = authService.findByStudentNo(studentNo);
                if (student == null) { skip++; continue; }

                if (courseService.isEnrolled(courseId, student.getId())) { skip++; continue; }
                courseService.addStudentToCourse(courseId, student.getId());
                success++;
            }
            return Result.success("成功导入 " + success + " 名学生，跳过 " + skip + " 名");
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}
