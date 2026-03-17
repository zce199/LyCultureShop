package com.Hqm.api.vo.user;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SendVerificationCodeResponseVO {
    private String message;
    private Long expireSeconds;  // 验证码过期时间
}