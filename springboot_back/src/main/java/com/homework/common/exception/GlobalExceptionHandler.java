package com.homework.common.exception;

import com.homework.common.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一捕获并格式化所有异常的返回结果
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常(@Validated/@Valid触发)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", message);
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), message);
    }

    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败: {}", message);
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), message);
    }

    /**
     * 处理数据库唯一约束冲突（重复插入）
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result handleDuplicateKey(DuplicateKeyException e) {
        log.warn("数据重复: {}", e.getMessage());
        String msg = e.getMessage();
        if (msg != null && msg.contains("course_code")) {
            return Result.error("课程编号已存在，请使用其他编号");
        }
        if (msg != null && msg.contains("username")) {
            return Result.error("用户名已存在");
        }
        if (msg != null && msg.contains("homework_no")) {
            return Result.error("作业编号已存在");
        }
        return Result.error("数据已存在，请检查是否重复提交");
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result handleIllegalArgument(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return Result.error(ErrorCode.PARAM_ERROR.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统内部异常", e);
        // 解析根因，避免只看到包装异常的null信息
        String detail = getRootCauseMessage(e);
        return Result.error(ErrorCode.SYSTEM_ERROR.getCode(),
                e.getClass().getSimpleName() + ": " + detail);
    }

    /**
     * 递归获取异常链中的根因消息
     */
    private String getRootCauseMessage(Throwable t) {
        String msg = t.getMessage();
        Throwable cause = t.getCause();
        // 如果当前消息为空但有cause，递归查找
        while ((msg == null || msg.trim().isEmpty()) && cause != null) {
            msg = cause.getMessage();
            cause = cause.getCause();
        }
        return msg != null ? msg : "(未知原因)";
    }
}
