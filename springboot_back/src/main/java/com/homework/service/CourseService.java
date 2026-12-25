package com.homework.service;

import com.homework.entity.Course;
import com.homework.entity.User;
import com.homework.mapper.CourseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 课程服务
 */
@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    public List<Course> findAll() { return courseMapper.findAll(); }

    public Course findById(Long id) { return courseMapper.findById(id); }

    public List<Course> findByTeacherId(Long teacherId) { return courseMapper.findByTeacherId(teacherId); }

    public List<Course> findByStudentId(Long studentId) { return courseMapper.findByStudentId(studentId); }

    public void addCourse(Course course) {
        course.setStatus(1);  // 默认进行中
        courseMapper.insert(course);
    }

    public void updateCourse(Course course) {
        Course existing = courseMapper.findById(course.getId());
        if (existing == null) throw new RuntimeException("课程不存在");
        courseMapper.updateById(course);
    }

    public void deleteCourse(Long id) { courseMapper.deleteById(id); }

    // ========== 课程学生关系管理 ==========

    /** 查询课程已选学生 */
    public List<User> findStudentsByCourseId(Long courseId) {
        return courseMapper.findStudentsByCourseId(courseId);
    }

    /** 查询可选学生（未选此课的学生） */
    public List<User> findStudentsNotInCourse(Long courseId) {
        return courseMapper.findStudentsNotInCourse(courseId);
    }

    /** 添加学生到课程 */
    @Transactional
    public void addStudentToCourse(Long courseId, Long studentId) {
        courseMapper.insertCourseStudent(courseId, studentId);
        courseMapper.updateStudentCount(courseId, 1);
    }

    /** 从课程移除学生 */
    @Transactional
    public void removeStudentFromCourse(Long courseId, Long studentId) {
        courseMapper.deleteCourseStudent(courseId, studentId);
        courseMapper.updateStudentCount(courseId, -1);
    }

    /** 判断学生是否已选某课程 */
    public boolean isEnrolled(Long courseId, Long studentId) {
        return courseMapper.checkEnrollment(courseId, studentId) > 0;
    }
}
