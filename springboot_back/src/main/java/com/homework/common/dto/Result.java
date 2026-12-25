package com.homework.common.dto;

import lombok.Data;

/**
 * 统一API响应结果封装
 * 所有Controller接口的返回值都使用此包装
 */
@Data
public class Result {

    private int code;       // 状态码: 200-成功, 其他-失败(见ErrorCode)
    private String message; // 提示信息
    private Object data;    // 业务数据（使用Object，避免泛型推断问题）

    private Result() {}

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static Result success() {
        return success(null);
    }

    public static Result success(String message, Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static Result error(int code, String message) {
        Result result = new Result();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static Result error(String message) {
        return error(500, message);
    }
}
