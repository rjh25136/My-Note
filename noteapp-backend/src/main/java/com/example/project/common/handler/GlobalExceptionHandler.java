package com.example.project.common.handler; // 正确的子包路径

import com.example.project.common.Result;
import com.example.project.common.ex.BusinessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus; // 必须导入这个类

// 关键注解：@RestControllerAdvice（不能漏）
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 关键：@ExceptionHandler(BusinessException.class)（指定处理的异常类型）
    @ExceptionHandler(BusinessException.class)
    // 关键：@ResponseStatus(HttpStatus.BAD_REQUEST)（返回400状态码）
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBusinessException(BusinessException e) {
        // 必须确保 e 有 getCode() 和 getMessage() 方法
        return Result.fail(e.getCode(), e.getMessage());
    }
}
