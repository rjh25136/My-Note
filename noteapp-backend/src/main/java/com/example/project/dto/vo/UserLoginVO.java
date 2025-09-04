package com.example.project.dto.vo;

import lombok.Data;

/**
 * 用户登录成功后返回给前端的数据封装
 */
@Data
public class UserLoginVO {
    private Long id;  // 用户ID
    private String username;  // 用户名
    private String token;  // 登录令牌（简化版，实际项目建议用JWT）
}