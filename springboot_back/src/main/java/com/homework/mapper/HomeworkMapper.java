package com.homework.mapper;

import com.homework.entity.Homework;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业数据访问层
 */
@Mapper
public interface HomeworkMapper {

    Homework findById(@Param("id") Long id);

    List<Homework> findByCourseId(@Param("courseId") Long courseId);

    List<Homework> findByPublisherId(@Param("publisherId") Long publisherId);

    List<Homework> findPublishedByStudentId(@Param("studentId") Long studentId);

    List<Homework> findAll();

    int insert(Homework homework);

    int updateById(Homework homework);

    int updateSubmitCount(@Param("id") Long id, @Param("delta") int delta);

    /** 扫描已过deadline但仍为"已发布"状态的作业，用于定时自动截止 */
    List<Homework> findExpiredPublished();
}
