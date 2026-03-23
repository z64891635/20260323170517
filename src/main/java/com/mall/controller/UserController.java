package com.mall.controller;

import com.mall.common.Result;
import com.mall.dto.UserLoginDTO;
import com.mall.dto.UserRegisterDTO;
import com.mall.entity.User;
import com.mall.interceptor.AuthInterceptor;
import com.mall.service.UserService;
import com.mall.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@Tag(name = "用户管理", description = "用户注册、登录、信息管理")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody UserRegisterDTO dto) {
        return Result.success(userService.register(dto));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @Operation(summary = "获取当前用户信息", description = "需要登录 Token")
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        return Result.success(userService.getUserById(userId));
    }

    @Operation(summary = "更新用户信息", description = "需要登录 Token")
    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody User user) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        userService.updateUser(userId, user);
        return Result.success();
    }

    @Operation(summary = "修改密码", description = "需要登录 Token，参数：oldPassword、newPassword")
    @PostMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        Long userId = AuthInterceptor.USER_ID_HOLDER.get();
        userService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
        return Result.success();
    }
}
