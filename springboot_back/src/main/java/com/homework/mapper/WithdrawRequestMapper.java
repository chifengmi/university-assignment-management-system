package com.homework.mapper;

import com.homework.entity.WithdrawRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 退课申请数据访问层
 */
@Mapper
public interface WithdrawRequestMapper {

    WithdrawRequest findById(@Param("id") Long id);

    /** 查询某学生的所有退课申请（含课程名和审批人名） */
    List<WithdrawRequest> findByStudentId(@Param("studentId") Long studentId);

    /** 查询某课程的所有待审批退课申请 */
    List<WithdrawRequest> findPendingByCourseId(@Param("courseId") Long courseId);

    /** 查询所有待审批申请（管理员用） */
    List<WithdrawRequest> findAllPending();

    /** 查询某学生某课程的待审批申请（防重复提交） */
    WithdrawRequest findPendingByCourseAndStudent(@Param("courseId") Long courseId,
                                                   @Param("studentId") Long studentId);

    int insert(WithdrawRequest request);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status,
                     @Param("reviewerId") Long reviewerId,
                     @Param("reviewComment") String reviewComment,
                     @Param("reviewedAt") java.time.LocalDateTime reviewedAt);
}
