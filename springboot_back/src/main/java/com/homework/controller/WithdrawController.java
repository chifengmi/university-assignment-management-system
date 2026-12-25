package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.service.WithdrawRequestService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 退课申请控制器
 * 学生提交申请 → 教师/管理员审批
 */
@RestController
@RequestMapping("/withdraw")
public class WithdrawController {

    @Autowired
    private WithdrawRequestService withdrawRequestService;

    /**
     * 学生提交退课申请
     * POST /api/withdraw/apply
     */
    @PostMapping("/apply")
    public Result apply(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        Long courseId = ((Number) body.get("courseId")).longValue();
        String reason = (String) body.getOrDefault("reason", "");
        withdrawRequestService.apply(courseId, studentId, reason);
        return Result.success("退课申请已提交");
    }

    /**
     * 教师/管理员审批退课申请
     * PUT /api/withdraw/review
     */
    @RequireRole({0, 1})
    @PutMapping("/review")
    public Result review(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("currentUserId");
        Long requestId = ((Number) body.get("requestId")).longValue();
        Integer status = ((Number) body.get("status")).intValue(); // 1=同意, 2=拒绝
        String comment = (String) body.getOrDefault("comment", "");
        withdrawRequestService.review(requestId, status, reviewerId, comment);
        return Result.success(status == 1 ? "已同意退课" : "已拒绝退课");
    }

    /** 学生查看自己的退课申请记录 */
    @GetMapping("/my")
    public Result myRequests(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        return Result.success(withdrawRequestService.findByStudentId(studentId));
    }

    /** 教师查看某课程的待审批退课申请 */
    @GetMapping("/pending/course/{courseId}")
    public Result pendingByCourse(@PathVariable Long courseId) {
        return Result.success(withdrawRequestService.findPendingByCourseId(courseId));
    }

    /** 管理员查看所有待审批申请 */
    @GetMapping("/pending/all")
    public Result allPending() {
        return Result.success(withdrawRequestService.findAllPending());
    }
}
