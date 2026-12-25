package com.homework.service;

import com.homework.common.exception.BusinessException;
import com.homework.common.exception.ErrorCode;
import com.homework.entity.Homework;
import com.homework.entity.Submission;
import com.homework.mapper.HomeworkMapper;
import com.homework.mapper.SubmissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提交服务
 */
@Service
public class SubmissionService {

    @Autowired
    private SubmissionMapper submissionMapper;

    @Autowired
    private HomeworkMapper homeworkMapper;

    @Transactional
    public void submit(Long studentId, Long homeworkId, String content, String attachmentUrl, String fileName) {
        // 校验作业是否存在且已发布
        Homework homework = homeworkMapper.findById(homeworkId);
        if (homework == null) throw new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
        if (homework.getStatus() == 0) throw new BusinessException("该作业尚未发布");

        // 截止时间校验
        LocalDateTime now = LocalDateTime.now();
        boolean isLate = now.isAfter(homework.getDeadline());
        if (homework.getStatus() == 2 || homework.getStatus() == 3) {
            throw new BusinessException(ErrorCode.HOMEWORK_DEADLINE_PASSED);
        }

        // 防重复提交
        Submission existing = submissionMapper.findByHomeworkAndStudent(homeworkId, studentId);
        if (existing != null) {
            if (existing.getStatus() == 2) {
                throw new BusinessException(ErrorCode.ALREADY_GRADED);
            }
            throw new BusinessException(ErrorCode.HOMEWORK_ALREADY_SUBMITTED);
        }

        // 4. 构建提交记录并插入
        Submission submission = new Submission();
        submission.setHomeworkId(homeworkId);
        submission.setStudentId(studentId);
        submission.setContent(content);
        submission.setAttachmentUrl(attachmentUrl);
        submission.setFileName(fileName);
        submission.setSubmitTime(now);
        submission.setLateSubmit(isLate ? 1 : 0);
        submission.setStatus(1);  // 待批改

        submissionMapper.insert(submission);

        // 5. 更新作业的提交计数
        homeworkMapper.updateSubmitCount(homeworkId, 1);
    }

    public Submission findById(Long id) { return submissionMapper.findById(id); }

    public List<Submission> findByHomeworkId(Long homeworkId) { return submissionMapper.findByHomeworkId(homeworkId); }

    public List<Submission> findByStudentId(Long studentId) { return submissionMapper.findByStudentId(studentId); }
}
