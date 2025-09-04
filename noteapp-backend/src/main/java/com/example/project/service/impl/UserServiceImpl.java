package com.example.project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.project.common.ex.BusinessException;
import com.example.project.dto.form.UserCreateForm;
import com.example.project.dto.form.UserLoginForm;
import com.example.project.dto.vo.UserLoginVO;
import com.example.project.dto.vo.UserVO;
import com.example.project.entity.User;
import com.example.project.mapper.UserMapper;
import com.example.project.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

// 注意：删除了 PasswordEncoder 的导入和注入

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    // 1. 删除 PasswordEncoder 的注入代码
    // private final PasswordEncoder passwordEncoder;
    // public UserServiceImpl(PasswordEncoder passwordEncoder) { this.passwordEncoder = passwordEncoder; }

    @Override
    public UserLoginVO login(UserLoginForm form) {
        // 2. 登录逻辑：直接比对明文密码（删除加密校验）
        User user = getOne(new QueryWrapper<User>()
                .eq("username", form.getUsername())
                .eq("status", 1)); // 只查正常状态的用户

        // 直接比对输入密码和数据库明文密码
        if (user == null || !form.getPassword().equals(user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        // 生成简化 Token（逻辑不变）
        String token = "NOTE_TOKEN_" + System.currentTimeMillis() + "_" + user.getId();

        UserLoginVO loginVO = new UserLoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setToken(token);
        return loginVO;
    }

    @Override
    public UserVO createUser(UserCreateForm form) {
        // 3. 注册逻辑：直接存储明文密码（删除加密逻辑）
        // 校验用户名是否已存在（逻辑不变）
        if (getOne(new QueryWrapper<User>().eq("username", form.getUsername())) != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 直接存储明文密码（无需加密）
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword()); // 明文存储
        user.setStatus(1); // 默认正常状态
        baseMapper.insert(user);

        // 封装 VO 返回（逻辑不变）
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public UserVO getUserById(Long id) {
        // 该方法无密码相关逻辑，保持不变
        User user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }
}