package com.Hqm.MyUser.service.impl;

import com.Hqm.MyUser.service.VerificationCodeService;
import com.Hqm.api.dto.user.SendVerificationCodeRequestDTO;
import com.Hqm.api.vo.user.SendVerificationCodeResponseVO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.MyUser.utils.MailUtil;
import com.Hqm.common.utils.VerificationCodeUtil;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @author: Hqm
 * @date: 2026/1/14 12:41
 */

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {

    @Autowired
    private MailUtil mailUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Value("${verification.code.expire:300}")
    private Long expireSeconds;

    @Value("${verification.code.length:6}")
    private Integer codeLength;

    private static final String REDIS_KEY_PREFIX = "verification:code:";
    private static final String SEND_COUNT_PREFIX = "verification:count:";

    /**
     * 发送验证码
     */
    @Override
    public SendVerificationCodeResponseVO sendVerificationCode(SendVerificationCodeRequestDTO request) {
        String email = request.getEmail();
        String type = request.getType();

        String countKey =  SEND_COUNT_PREFIX + type + ":" + email;
        String countStr = redisTemplate.opsForValue().get(countKey);

        if (countStr != null) {
            int count = Integer.parseInt(countStr);
            if (count >= 3) {
                throw new BusinessException(StatusCode.SEND_TOO_FREQUENTLY);
            }
            redisTemplate.opsForValue().increment(countKey);
        } else {
            redisTemplate.opsForValue().set(countKey, "1", 1, TimeUnit.HOURS);
        }

        String code = VerificationCodeUtil.generateNumericCode(codeLength);
        String codeKey = REDIS_KEY_PREFIX + type + ":" + email;

        try {
            mailUtil.sendVerificationCode(email, code, type);
        } catch (MessagingException e) {
            // 捕获MessagingException并抛出自定义异常
            throw new BusinessException(StatusCode.EMAIL_SEND_FAILED);
        }
        redisTemplate.opsForValue().set(
                codeKey,
                code,
                expireSeconds,
                TimeUnit.SECONDS
        );
        return new SendVerificationCodeResponseVO("验证码已发送", expireSeconds);
    }

    /**
     * 验证码校验
     */
    @Override
    public boolean verifyCode(String email, String code, String type) {

        String key = "verification:code:" + type + ":" + email;

        String storedCode = redisTemplate.opsForValue().get(key);

        if (storedCode == null) {
            throw new BusinessException(StatusCode.VERIFICATION_CODE_NOT_FOUND);
        }

        if (!storedCode.equals(code)) {
            throw new BusinessException(StatusCode.VERIFICATION_CODE_WRONG);
        }

        redisTemplate.delete(key);
        redisTemplate.delete(SEND_COUNT_PREFIX + email);
        return true;
    }
}
