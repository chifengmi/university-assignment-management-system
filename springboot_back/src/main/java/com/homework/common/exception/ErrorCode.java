package com.homework.common.exception;

/**
 * 系统业务异常枚举
 */
public enum ErrorCode {

    SUCCESS(200, "操作成功"),

    // 通用错误 (1xxx)
    SYSTEM_ERROR(1001, "系统内部错误"),
    PARAM_ERROR(1002, "参数校验失败"),
    UNAUTHORIZED(1003, "未登录或登录已过期"),
    FORBIDDEN(1004, "无权限访问该资源"),
    FILE_UPLOAD_ERROR(1005, "文件上传失败"),
    FILE_TYPE_ERROR(1006, "文件类型不支持"),
    DATA_NOT_FOUND(1007, "数据不存在"),

    // 用户相关 (2xxx)
    USER_EXISTS(2001, "用户名已存在"),
    USER_NOT_FOUND(2002, "用户不存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    STUDENT_NO_EXISTS(2004, "学号已被注册"),

    // 作业相关 (3xxx)
    HOMEWORK_NOT_FOUND(3001, "作业不存在"),
    HOMEWORK_ALREADY_SUBMITTED(3002, "已提交，不可重复提交"),
    HOMEWORK_DEADLINE_PASSED(3003, "已超过截止时间，无法提交"),
    HOMEWORK_STATUS_ERROR(3004, "作业状态不允许此操作"),
    SUBMISSION_NOT_FOUND(3005, "提交记录不存在"),
    ALREADY_GRADED(3006, "该作业已批改，不可重复提交"),

    // 课程相关 (4xxx)
    COURSE_NOT_FOUND(4001, "课程不存在"),
    ALREADY_SELECTED(4002, "已选过该课程");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
