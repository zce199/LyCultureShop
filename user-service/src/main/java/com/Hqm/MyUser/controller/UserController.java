package com.Hqm.MyUser.controller;

import com.Hqm.MyUser.bean.TUser;
import com.Hqm.MyUser.service.UserService;
import com.Hqm.api.dto.user.*;
import com.Hqm.api.vo.user.LoginResponseVO;
import com.Hqm.api.vo.user.RegisterResponseVO;
import com.Hqm.api.vo.user.SendVerificationCodeResponseVO;
import com.Hqm.common.result.Result;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public List<TUser> test() {
        return userService.test();
    }

    @PostMapping("/register")
    public Result<RegisterResponseVO> register(
            @Valid @RequestBody RegisterRequestDTO request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login-password")
    public Result<LoginResponseVO> login(
            @Valid @RequestBody PasswordLoginRequestDTO request) {
        return Result.success(userService.loginWithPassword(request));
    }

    @PostMapping("/login-code")
    public Result<LoginResponseVO> loginWithCode(
            @Valid @RequestBody EmailLoginRequestDTO request) {
        return Result.success(userService.loginWithEmailCode(request));
    }

    @PostMapping("/send-code")
    public Result<SendVerificationCodeResponseVO> sendCode(
            @Valid @RequestBody SendVerificationCodeRequestDTO request) {
        return Result.success(userService.sendVerificationCode(request));
    }

}
