package com.homework.controller;

import com.homework.common.annotation.RequireRole;
import com.homework.common.dto.Result;
import com.homework.service.AnnouncementService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /** 获取某课程的所有公告 */
    @GetMapping("/course/{courseId}")
    public Result listByCourse(@PathVariable Long courseId) {
        return Result.success(announcementService.findByCourseId(courseId));
    }

    /** 发布公告 */
    @RequireRole({0, 1})
    @PostMapping
    public Result publish(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long publisherId = (Long) request.getAttribute("currentUserId");
        Long courseId = Long.parseLong(body.get("courseId"));
        String title = body.get("title");
        String content = body.get("content");

        announcementService.publish(courseId, publisherId, title, content);
        return Result.success("发布成功");
    }

    /** 删除公告 */
    @RequireRole({0, 1})
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success("删除成功");
    }
}