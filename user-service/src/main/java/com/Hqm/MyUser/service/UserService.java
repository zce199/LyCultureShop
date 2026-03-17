package com.Hqm.MyUser.service;

import com.Hqm.MyUser.bean.TUser;
import com.Hqm.api.dto.user.*;
import com.Hqm.api.vo.user.LoginResponseVO;
import com.Hqm.api.vo.user.RegisterResponseVO;
import com.Hqm.api.vo.user.SendVerificationCodeResponseVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface UserService extends IService<TUser> {
    List<TUser> test();
    LoginResponseVO loginWithPassword(PasswordLoginRequestDTO request);
    RegisterResponseVO register(RegisterRequestDTO request);

    SendVerificationCodeResponseVO sendVerificationCode(SendVerificationCodeRequestDTO request);
    LoginResponseVO loginWithEmailCode(EmailLoginRequestDTO request);
}