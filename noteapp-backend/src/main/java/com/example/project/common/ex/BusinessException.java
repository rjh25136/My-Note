package com.example.project.common.ex;

import lombok.Getter; // 导入 Lombok 的 Getter

// 添加 @Getter 注解，自动生成 getCode() 方法
@Getter
public class BusinessException extends RuntimeException {
    private final int code; // 错误码

    // 构造方法：接收错误码和错误信息
    public BusinessException(int code, String message) {
        super(message); // 调用父类的 message 初始化
        this.code = code;
    }
}