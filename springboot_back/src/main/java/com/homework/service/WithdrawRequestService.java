package com.homework.service;

import com.homework.common.exception.BusinessException;
import com.homework.entity.WithdrawRequest;
import com.homework.entity.Course;
import com.homework.mapper.CourseMapper;
import com.homework.mapper.WithdrawRequestMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 退课申请服务
 * 流程: 学生申请 → 教师/管理员审批(同意/拒绝) → 同意后自动从课程移除学生
 */
@Service
public class WithdrawRequestService {

    @Autowired
    private WithdrawRequestMapper withdrawRequestMapper;

    @Autowired
    private CourseMapper courseMapper;

    /**
     * 学生提交退课申请
     */
    public void apply(Long courseId, Long studentId, String reason) {
        // 检查是否已有待审批的申请
        WithdrawRequest existing = withdrawRequestMapper.findPendingByCourseAndStudent(courseId, studentId);
        if (existing != null) {
            throw new BusinessException("你已提交过退课申请，请等待审批结果");
        }
        // 检查学生是否已选课
        if (courseMapper.checkEnrollment(courseId, studentId) == 0) {
            throw new BusinessException("你尚未选修该课程");
        }

        WithdrawRequest req = new WithdrawRequest();
        req.setCourseId(courseId);
        req.setStudentId(studentId);
        req.setReason(reason);
        withdrawRequestMapper.insert(req);
    }

    /**
     * 审批退课申请（同意/拒绝）
     * 同意后自动移除选课关系
     */
    @Transactional
    public void review(Long requestId, Integer status, Long reviewerId, String comment) {
        WithdrawRequest req = withdrawRequestMapper.findById(requestId);
        if (req == null) throw new BusinessException("申请不存在");
        if (req.getStatus() != 0) throw new BusinessException("该申请已被处理");

        withdrawRequestMapper.updateStatus(requestId, status, reviewerId, comment, LocalDateTime.now());

        // 同意：自动移除选课关系
        if (status == 1) {
            if (courseMapper.checkEnrollment(req.getCourseId(), req.getStudentId()) > 0) {
                courseMapper.deleteCourseStudent(req.getCourseId(), req.getStudentId());
                courseMapper.updateStudentCount(req.getCourseId(), -1);
            }
        }
    }

    /** 学生查看自己的退课申请记录 */
    public List<WithdrawRequest> findByStudentId(Long studentId) {
        return withdrawRequestMapper.findByStudentId(studentId);
    }

    /** 查看某课程待审批的退课申请 */
    public List<WithdrawRequest> findPendingByCourseId(Long courseId) {
        return withdrawRequestMapper.findPendingByCourseId(courseId);
    }

    /** 查看所有待审批申请 */
    public List<WithdrawRequest> findAllPending() {
        return withdrawRequestMapper.findAllPending();
    }
}
