package com.Hqm.common.utils;

import org.apache.commons.lang3.RandomStringUtils;

import java.security.SecureRandom;

/**
 * @author: Hqm
 * @date: 2026/1/14 12:42
 */

public class VerificationCodeUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateNumericCode(int length) {
        return RandomStringUtils.randomNumeric(length);
    }

    public static String generateAlphaNumericCode(int length) {
        return RandomStringUtils.randomAlphanumeric(length).toUpperCase();
    }

    public static String generateCode(int length, boolean includeLetters) {
        if (includeLetters) {
            return generateAlphaNumericCode(length);
        }
        return generateNumericCode(length);
    }
}