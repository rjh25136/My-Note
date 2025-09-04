package com.example.project.dto.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户基本信息返回VO，用于前端展示用户详情
 */
@Data
public class UserVO {
    private Long id;  // 用户ID
    private String username;  // 用户名
    private LocalDateTime createTime;  // 账号创建时间
}