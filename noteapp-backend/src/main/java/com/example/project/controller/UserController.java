package com.example.project.controller;

import com.example.project.common.Result;
import com.example.project.dto.form.UserCreateForm;
import com.example.project.dto.form.UserLoginForm;
import com.example.project.dto.vo.UserLoginVO;
import com.example.project.dto.vo.UserVO;
import com.example.project.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "登录、注册接口")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserLoginVO> login(@Valid @RequestBody UserLoginForm form) {
        return Result.success(userService.login(form));
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<UserVO> register(@Valid @RequestBody UserCreateForm form) {
        return Result.success(userService.createUser(form));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询用户信息")
    public Result<UserVO> getUserInfo(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }
}