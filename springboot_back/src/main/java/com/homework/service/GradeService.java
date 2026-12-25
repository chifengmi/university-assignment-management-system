package com.homework.service;

import com.homework.common.exception.BusinessException;
import com.homework.common.exception.ErrorCode;
import com.homework.entity.Grade;
import com.homework.entity.Submission;
import com.homework.mapper.GradeMapper;
import com.homework.mapper.SubmissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Map;

/**
 * 成绩与统计服务
 */
@Service
public class GradeService {

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    @Transactional
    public void grade(Long teacherId, Long submissionId, BigDecimal score, String comment) {
        // 1. 获取提交记录
        Submission sub = submissionMapper.findById(submissionId);
        if (sub == null) throw new BusinessException(ErrorCode.SUBMISSION_NOT_FOUND);
        if (sub.getStatus() == 2) throw new BusinessException("该作业已被批改，请先撤销原成绩");

        // 2. 分数合法性校验
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("分数不能为负数");
        }

        // 3. 插入成绩记录
        Grade grade = new Grade();
        grade.setSubmissionId(submissionId);
        grade.setHomeworkId(sub.getHomeworkId());
        grade.setStudentId(sub.getStudentId());
        grade.setTeacherId(teacherId);
        grade.setScore(score);
        grade.setComment(comment);
        grade.setGradeTime(LocalDateTime.now());

        gradeMapper.insert(grade);

        // 4. 更新提交记录状态为"已批改"
        submissionMapper.updateStatusById(submissionId, 2);
    }

    /**
     * 修改已有批改成绩
     */
    @Transactional
    public void updateGrade(Long gradeId, BigDecimal score, String comment) {
        // 直接通过成绩记录ID更新
        Grade g = new Grade();
        g.setId(gradeId);
        g.setScore(score);
        g.setComment(comment);
        gradeMapper.updateById(g);
    }

    // ========== 复杂统计查询 ==========

    /** 按课程统计完成率与平均分 */
    public List<Map<String, Object>> statsByCourse(Long courseId) { return gradeMapper.statsByCourse(courseId); }

    /** 按作业粒度统计 */
    public List<Map<String, Object>> statsByHomework(Long courseId) { return gradeMapper.statsByHomework(courseId); }

    /** 学生个人成绩汇总 */
    public Map<String, Object> studentScoreSummary(Long studentId) { return gradeMapper.studentScoreSummary(studentId); }

    /** 班级排名 */
    public List<Map<String, Object>> classRanking(Long courseId) { return gradeMapper.classRanking(courseId); }

    /** 教师工作量统计 */
    public List<Map<String, Object>> teacherWorkloadStats(Long teacherId) { return gradeMapper.teacherWorkloadStats(teacherId); }

    public Grade findBySubmissionId(Long submissionId) { return gradeMapper.findBySubmissionId(submissionId); }
    public List<Grade> findByHomeworkId(Long homeworkId) { return gradeMapper.findByHomeworkId(homeworkId); }
    public List<Grade> findByStudentId(Long studentId) { return gradeMapper.findByStudentId(studentId); }

    /** 成绩矩阵：将原始数据转换为学生×作业二维结构 */
    public Map<String, Object> gradeMatrix(Long courseId) {
        List<Map<String, Object>> raw = gradeMapper.findMatrixByCourseId(courseId);

        // 提取作业列表（去重排序）
        Set<Long> hwIds = new java.util.LinkedHashSet<>();
        java.util.List<Map<String, Object>> homeworks = new java.util.ArrayList<>();
        for (Map<String, Object> row : raw) {
            Long hwId = ((Number) row.get("homework_id")).longValue();
            if (!hwIds.contains(hwId)) {
                hwIds.add(hwId);
                Map<String, Object> hw = new java.util.HashMap<>();
                hw.put("id", hwId);
                hw.put("title", row.get("homework_title"));
                hw.put("totalScore", row.get("total_score"));
                hw.put("deadline", row.get("deadline"));
                homeworks.add(hw);
            }
        }

        // 按学生分组
        Map<Long, Map<String, Object>> studentMap = new java.util.LinkedHashMap<>();
        for (Map<String, Object> row : raw) {
            Long sid = ((Number) row.get("student_id")).longValue();
            if (!studentMap.containsKey(sid)) {
                Map<String, Object> student = new java.util.HashMap<>();
                student.put("studentId", sid);
                student.put("studentNo", row.get("student_no"));
                student.put("studentName", row.get("student_name"));
                Map<String, Object> scores = new java.util.LinkedHashMap<>();
                // 初始化所有作业为未提交
                for (Map<String, Object> hw : homeworks) {
                    scores.put("hw_" + hw.get("id"), null);
                }
                student.put("scores", scores);
                studentMap.put(sid, student);
            }

            Map<String, Object> student = studentMap.get(sid);
            Map<String, Object> scores = (Map<String, Object>) student.get("scores");
            Long hwId = ((Number) row.get("homework_id")).longValue();
            String key = "hw_" + hwId;

            if (row.get("submission_id") != null) {
                Map<String, Object> entry = new java.util.HashMap<>();
                entry.put("submissionId", row.get("submission_id"));
                entry.put("submissionStatus", row.get("submission_status"));
                entry.put("score", row.get("score"));
                entry.put("comment", row.get("comment"));
                entry.put("gradeId", row.get("grade_id"));
                entry.put("totalScore", row.get("total_score"));
                scores.put(key, entry);
            }
        }

        // 计算每个学生的平均分
        java.util.List<Map<String, Object>> students = new java.util.ArrayList<>();
        for (Map.Entry<Long, Map<String, Object>> entry : studentMap.entrySet()) {
            Map<String, Object> st = entry.getValue();
            Map<String, Object> scores = (Map<String, Object>) st.get("scores");
            double total = 0;
            int count = 0;
            for (Map.Entry<String, Object> se : scores.entrySet()) {
                if (se.getValue() != null) {
                    Map<String, Object> entry2 = (Map<String, Object>) se.getValue();
                    if (entry2.get("score") != null) {
                        total += ((Number) entry2.get("score")).doubleValue();
                        count++;
                    }
                }
            }
            st.put("avgScore", count > 0 ? Math.round(total / count * 10.0) / 10.0 : 0);
            st.put("gradedCount", count);
            students.add(st);
        }

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("homeworks", homeworks);
        result.put("students", students);
        return result;
    }

    /** 导出成绩矩阵为Excel字节数组 */
    public byte[] exportGradeExcel(Long courseId) throws Exception {
        Map<String, Object> matrix = gradeMatrix(courseId);
        java.util.List<Map<String, Object>> homeworks = (java.util.List<Map<String, Object>>) matrix.get("homeworks");
        java.util.List<Map<String, Object>> students = (java.util.List<Map<String, Object>>) matrix.get("students");

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.xssf.usermodel.XSSFSheet sheet = wb.createSheet("成绩矩阵");

            // 表头样式
            org.apache.poi.xssf.usermodel.XSSFCellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
            org.apache.poi.xssf.usermodel.XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 创建表头: 学号 | 姓名 | 作业1 | 作业2 | ... | 平均分
            org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("学号");
            headerRow.createCell(1).setCellValue("姓名");
            int col = 2;
            for (Map<String, Object> hw : homeworks) {
                org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(col++);
                cell.setCellValue((String) hw.get("title"));
            }
            headerRow.createCell(col).setCellValue("平均分");
            for (int i = 0; i <= col; i++) {
                headerRow.getCell(i).setCellStyle(headerStyle);
            }

            // 填充数据
            int rowIdx = 1;
            for (Map<String, Object> stu : students) {
                org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue((String) stu.get("studentNo"));
                row.createCell(1).setCellValue((String) stu.get("studentName"));

                int c = 2;
                Map<String, Object> scores = (Map<String, Object>) stu.get("scores");
                for (Map<String, Object> hw : homeworks) {
                    String key = "hw_" + hw.get("id");
                    Object entry = scores.get(key);
                    if (entry != null) {
                        Map<String, Object> e = (Map<String, Object>) entry;
                        if (e.get("score") != null) {
                            row.createCell(c).setCellValue(((Number) e.get("score")).doubleValue());
                        } else {
                            row.createCell(c).setCellValue("待批");
                        }
                    } else {
                        row.createCell(c).setCellValue("未交");
                    }
                    c++;
                }
                row.createCell(c).setCellValue(stu.get("avgScore") != null ? ((Number) stu.get("avgScore")).doubleValue() : 0);
            }

            // 自动调整列宽
            for (int i = 0; i <= col; i++) {
                sheet.autoSizeColumn(i);
            }

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }
}
