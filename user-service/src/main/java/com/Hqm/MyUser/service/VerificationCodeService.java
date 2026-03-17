package com.Hqm.MyUser.service;

import com.Hqm.api.dto.user.SendVerificationCodeRequestDTO;
import com.Hqm.api.vo.user.SendVerificationCodeResponseVO;

/**
 * @author: Hqm
 * @date: 2026/1/14 12:41
 */

public interface VerificationCodeService {
    SendVerificationCodeResponseVO sendVerificationCode(SendVerificationCodeRequestDTO request);
    boolean verifyCode(String email, String code, String type);
}
