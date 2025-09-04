package com.example.project.common;

import lombok.Data;

@Data
public class Result<T> {
    private int code; // 200-成功，400-参数错，500-系统错
    private String message;
    private T data;

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setMessage("操作成功");
        res.setData(data);
        return res;
    }

    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 失败响应
    public static <T> Result<T> fail(int code, String message) {
        Result<T> res = new Result<>();
        res.setCode(code);
        res.setMessage(message);
        return res;
    }

    public static <T> Result<T> fail(String message) {
        return fail(500, message);
    }
}