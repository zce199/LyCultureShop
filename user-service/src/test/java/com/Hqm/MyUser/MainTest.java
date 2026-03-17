package com.Hqm.MyUser;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @author: Hqm
 * @date: 2026/1/11 16:24
 */



/**
 * 用于生成 BCrypt 加密密码的临时工具类。
 * 仅在测试/开发阶段使用，用于准备数据库测试数据。
 */
public class MainTest {

    public static void main(String[] args) {
        // 创建 BCryptPasswordEncoder 实例
        BCryptPasswordEncoder encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

        // 替换为你实际想设置的测试密码
        String rawPassword = "199200";

        System.out.println("加密密码: " +encoder.encode(rawPassword));


    }
}