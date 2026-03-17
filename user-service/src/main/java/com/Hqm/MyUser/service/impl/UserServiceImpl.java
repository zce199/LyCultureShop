package com.Hqm.MyUser.service.impl;

import com.Hqm.MyUser.bean.TUser;
import com.Hqm.MyUser.mapper.UserMapper;
import com.Hqm.MyUser.service.UserService;
import com.Hqm.api.dto.user.*;
import com.Hqm.api.vo.user.LoginResponseVO;
import com.Hqm.api.vo.user.RegisterResponseVO;
import com.Hqm.api.vo.user.SendVerificationCodeResponseVO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.common.utils.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author Hqm
 * @since 2026-01-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, TUser> implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    //默认头像
    private static final String DEFAULT_AVATAR =
            "https://your-domain/static/avatar/default.png";


    @Autowired
    private VerificationCodeServiceImpl verificationCodeService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<TUser> test() {
        return this.list();
    }

    /**
     * 邮箱和密码登录
     */
    @Override
    public LoginResponseVO loginWithPassword(PasswordLoginRequestDTO request) {

        TUser user = userMapper.selectOne(
                new LambdaQueryWrapper<TUser>()
                        .eq(TUser::getEmail, request.getEmail())
        );

        if (user == null) {//用户为空
            throw new BusinessException(StatusCode.USER_NOT_EXIST);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {//用户状态异常
            throw new BusinessException(StatusCode.FORBIDDEN);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {//密码错误
            throw new BusinessException(StatusCode.PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return new LoginResponseVO(
                token,
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getAvatar() == null ? "" : user.getAvatar() // 处理空值情况
        );

    }
    /**
     * 邮箱和验证码登录
     */
    @Override
    public LoginResponseVO loginWithEmailCode(EmailLoginRequestDTO request) {
        String email = request.getEmail();
        String code = request.getCode();

        verificationCodeService.verifyCode(email, code, "login");

        LambdaQueryWrapper<TUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TUser::getEmail, email);
        TUser user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException(StatusCode.USER_NOT_EXIST);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(StatusCode.FORBIDDEN);
        }
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return new LoginResponseVO(
                token,
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getAvatar()
        );
    }

    /**
     * 用户注册（通过邮箱和邮箱验证码、用户密码、用户名）
     */
    public RegisterResponseVO register(RegisterRequestDTO request) {

        // 1. 验证码校验（注册强制步骤）
        verificationCodeService.verifyCode(
                request.getEmail(),
                request.getCode(),
                "register"
        );

        // 2. 邮箱唯一
        if (userMapper.selectCount(
                new LambdaQueryWrapper<TUser>()
                        .eq(TUser::getEmail, request.getEmail())
        ) > 0) {
            throw new BusinessException(StatusCode.EMAIL_ALREADY_EXISTS);
        }

        // 3. 用户名唯一
        if (userMapper.selectCount(
                new LambdaQueryWrapper<TUser>()
                        .eq(TUser::getUsername, request.getUsername())
        ) > 0) {
            throw new BusinessException(StatusCode.USERNAME_ALREADY_EXISTS);
        }

        // 4. 创建用户
        TUser user = new TUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(0);
        user.setStatus((byte) 1);
        user.setBalance(BigDecimal.ZERO);
        user.setAvatar(DEFAULT_AVATAR);


        userMapper.insert(user);

        return new RegisterResponseVO(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole(),
                user.getAvatar()
        );
    }


    @Override
    public SendVerificationCodeResponseVO sendVerificationCode(SendVerificationCodeRequestDTO request) {
        return verificationCodeService.sendVerificationCode(request);
    }


}
