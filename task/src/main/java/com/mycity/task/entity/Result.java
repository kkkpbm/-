package com.mycity.task.entity;

import lombok.Data;

/**
 * 通用返回结果
 * @param <T> 数据泛型
 */
@Data
public class Result<T> {

    // 响应码：200成功 500失败
    private int code;

    // 响应消息
    private String msg;

    // 响应数据
    private T data;

    // ==================== 成功 ====================
    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // ==================== 失败 ====================
    public static <T> Result<T> error() {
        return error(500, "操作失败");
    }

    public static <T> Result<T> error(String msg) {
        return error(500, msg);
    }

    public static <T> Result<T> error(int code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(null);
        return result;
    }
}