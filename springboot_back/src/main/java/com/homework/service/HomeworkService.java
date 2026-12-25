package com.homework.service;

import com.homework.common.exception.BusinessException;
import com.homework.common.exception.ErrorCode;
import com.homework.entity.Homework;
import com.homework.mapper.HomeworkMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业服务
 *
 * 状态: 0未发布 1已发布 2已截止 3已归档
 * 流转: 0→1→2→3, 3→2
 */
@Service
public class HomeworkService {

    @Autowired
    private HomeworkMapper homeworkMapper;

    /**
     * 定时任务：扫描并自动截止已过deadline的作业（状态1→2）
     * @return 本次自动截止的作业数量
     */
    public int autoCloseExpired() {
        List<Homework> expiredList = homeworkMapper.findExpiredPublished();
        int count = 0;
        for (Homework hw : expiredList) {
            hw.setStatus(2);
            homeworkMapper.updateById(hw);
            count++;
        }
        return count;
    }

    /**
     * 教师发布新作业
     */
    public void create(Homework homework, Long publisherId) {
        homework.setPublisherId(publisherId);
        homework.setSubmitCount(0);

        if (homework.getStatus() == null || homework.getStatus() == 1) {
            homework.setPublishTime(LocalDateTime.now());
        } else {
            homework.setStatus(0);  // 默认未发布
        }

        homeworkMapper.insert(homework);
    }

    /**
     * 发布作业（从未发布→已发布）
     */
    public void publish(Long homeworkId) {
        Homework hw = homeworkMapper.findById(homeworkId);
        if (hw == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (hw.getStatus() != 0) throw new BusinessException(ErrorCode.HOMEWORK_STATUS_ERROR);

        hw.setStatus(1);
        hw.setPublishTime(LocalDateTime.now());
        homeworkMapper.updateById(hw);
    }

    /**
     * 手动截止作业（已发布→已截止）
     */
    public void close(Long homeworkId) {
        Homework hw = homeworkMapper.findById(homeworkId);
        if (hw == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (hw.getStatus() != 1) throw new BusinessException(ErrorCode.HOMEWORK_STATUS_ERROR);

        hw.setStatus(2);
        homeworkMapper.updateById(hw);
    }

    /**
     * 归档作业（仅已截止→已归档）
     */
    public void archive(Long homeworkId) {
        Homework hw = homeworkMapper.findById(homeworkId);
        if (hw == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (hw.getStatus() != 2) throw new BusinessException("仅已截止状态的作业可以归档");

        hw.setStatus(3);
        homeworkMapper.updateById(hw);
    }

    /**
     * 恢复归档作业（已归档→已截止）
     */
    public void restore(Long homeworkId) {
        Homework hw = homeworkMapper.findById(homeworkId);
        if (hw == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (hw.getStatus() != 3) throw new BusinessException("仅已归档状态的作业可以恢复");

        hw.setStatus(2);
        homeworkMapper.updateById(hw);
    }

    /**
     * 编辑作业（仅未发布和已发布状态可编辑）
     */
    public void update(Homework homework) {
        Homework existing = homeworkMapper.findById(homework.getId());
        if (existing == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (existing.getStatus() >= 2) throw new BusinessException("已截止或归档的作业不可修改");

        homeworkMapper.updateById(homework);
    }

    public Homework findById(Long id) { return homeworkMapper.findById(id); }

    public List<Homework> findByCourseId(Long courseId) { return homeworkMapper.findByCourseId(courseId); }

    public List<Homework> findByPublisherId(Long publisherId) { return homeworkMapper.findByPublisherId(publisherId); }

    public List<Homework> findAll() { return homeworkMapper.findAll(); }

    /** 学生可见的已发布作业 */
    public List<Homework> findPublishedForStudent(Long studentId) { return homeworkMapper.findPublishedByStudentId(studentId); }
}
