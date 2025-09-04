package com.example.project.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.project.dto.form.UserCreateForm;
import com.example.project.dto.form.UserLoginForm;
import com.example.project.dto.vo.UserLoginVO;
import com.example.project.dto.vo.UserVO;
import com.example.project.entity.User;

/**
 * 用户服务接口，定义用户相关业务逻辑
 */
public interface UserService extends IService<User> {
    /**
     * 用户登录
     * @param loginForm 登录表单
     * @return 登录结果（含用户信息和token）
     */
    UserLoginVO login(UserLoginForm loginForm);

    /**
     * 创建用户（注册）
     * @param createForm 用户创建表单
     * @return 用户基本信息
     */
    UserVO createUser(UserCreateForm createForm);

    /**
     * 按ID查询用户
     * @param id 用户ID
     * @return 用户基本信息
     */
    UserVO getUserById(Long id);
}
