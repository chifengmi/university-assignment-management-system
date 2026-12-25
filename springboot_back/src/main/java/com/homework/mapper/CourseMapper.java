package com.homework.mapper;

import com.homework.entity.Course;
import com.homework.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程数据访问层
 */
@Mapper
public interface CourseMapper {

    Course findById(@Param("id") Long id);

    List<Course> findAll();

    List<Course> findByTeacherId(@Param("teacherId") Long teacherId);

    List<Course> findByStudentId(@Param("studentId") Long studentId);

    int insert(Course course);

    int updateById(Course course);

    int deleteById(@Param("id") Long id);

    int updateStudentCount(@Param("id") Long id, @Param("delta") int delta);

    // 课程学生关系管理
    List<User> findStudentsByCourseId(@Param("courseId") Long courseId);

    int insertCourseStudent(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    int deleteCourseStudent(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    /** 查询未选该课的学生（用于可选学生列表） */
    List<User> findStudentsNotInCourse(@Param("courseId") Long courseId);

    /** 判断学生是否已选某课程 (返回1表示已选) */
    int checkEnrollment(@Param("courseId") Long courseId, @Param("studentId") Long studentId);
}
