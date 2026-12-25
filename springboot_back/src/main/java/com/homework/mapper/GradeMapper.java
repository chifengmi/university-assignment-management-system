package com.homework.mapper;

import com.homework.entity.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 成绩数据访问层
 */
@Mapper
public interface GradeMapper {

    Grade findBySubmissionId(@Param("submissionId") Long submissionId);

    List<Grade> findByHomeworkId(@Param("homeworkId") Long homeworkId);

    List<Grade> findByStudentId(@Param("studentId") Long studentId);

    int insert(Grade grade);

    int updateById(Grade grade);

    // ========== 统计查询 ==========

    List<Map<String, Object>> statsByCourse(@Param("courseId") Long courseId);

    List<Map<String, Object>> statsByHomework(@Param("courseId") Long courseId);

    Map<String, Object> studentScoreSummary(@Param("studentId") Long studentId);

    List<Map<String, Object>> classRanking(@Param("courseId") Long courseId);

    List<Map<String, Object>> teacherWorkloadStats(@Param("teacherId") Long teacherId);

    List<Map<String, Object>> findMatrixByCourseId(@Param("courseId") Long courseId);
}
