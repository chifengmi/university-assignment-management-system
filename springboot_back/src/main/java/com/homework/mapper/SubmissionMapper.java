package com.homework.mapper;

import com.homework.entity.Submission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 提交记录数据访问层
 */
@Mapper
public interface SubmissionMapper {

    Submission findById(@Param("id") Long id);

    /**
     * 查询某学生对某作业的提交记录（用于防重复提交校验）
     */
    Submission findByHomeworkAndStudent(
            @Param("homeworkId") Long homeworkId,
            @Param("studentId") Long studentId);

    List<Submission> findByHomeworkId(@Param("homeworkId") Long homeworkId);

    List<Submission> findByStudentId(@Param("studentId") Long studentId);

    int insert(Submission submission);

    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);
}
