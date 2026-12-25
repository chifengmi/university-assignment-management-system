package com.homework.controller;

import com.homework.common.dto.Result;
import com.homework.entity.Submission;
import com.homework.service.SubmissionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 提交记录控制器
 * 学生提交作业，教师查看提交列表
 */
@RestController
@RequestMapping("/submission")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    /**
     * 学生提交作业（支持文件上传）
     * POST /api/submission/submit
     */
    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result submit(
            @RequestParam("homeworkId") Long homeworkId,
            @RequestParam(value = "content", required = false, defaultValue = "") String content,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpServletRequest request) {

        Long studentId = (Long) request.getAttribute("currentUserId");

        String attachmentUrl = null;
        String fileName = null;

        // 处理文件上传
        if (file != null && !file.isEmpty()) {
            try {
                // 生成唯一文件名: 学生ID_作业ID_时间戳.扩展名
                String originalName = file.getOriginalFilename();
                String ext = "";
                if (originalName != null && originalName.contains(".")) {
                    ext = originalName.substring(originalName.lastIndexOf("."));
                }
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                String savedName = studentId + "_" + homeworkId + "_" + timestamp + ext;

                // 确保上传目录存在
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                // 保存文件
                File dest = new File(uploadPath + savedName);
                file.transferTo(dest);

                attachmentUrl = "/api/submission/file/" + savedName;
                fileName = originalName;
            } catch (IOException e) {
                return Result.error("文件上传失败: " + e.getMessage());
            }
        }

        submissionService.submit(studentId, homeworkId, content, attachmentUrl, fileName);
        return Result.success("提交成功");
    }

    /**
     * 下载/预览提交的附件文件
     * GET /api/submission/file/{fileName}
     */
    @GetMapping("/file/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        try {
            Path filePath = Paths.get(uploadPath).resolve(fileName).normalize();
            Resource resource = new FileSystemResource(filePath);

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // 检测MIME类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /** 查看某作业的所有提交（教师用） */
    @GetMapping("/homework/{homeworkId}")
    public Result listByHomework(@PathVariable Long homeworkId) {
        return Result.success(submissionService.findByHomeworkId(homeworkId));
    }

    /** 我的提交记录（学生用） */
    @GetMapping("/my")
    public Result mySubmissions(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("currentUserId");
        return Result.success(submissionService.findByStudentId(studentId));
    }

    /** 提交记录详情 */
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id) {
        return Result.success(submissionService.findById(id));
    }
}
