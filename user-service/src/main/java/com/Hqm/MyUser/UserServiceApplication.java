package com.Hqm.MyUser;

/**
 * @author: Hqm
 * @date: 2026/1/9 10:15
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import com.Hqm.common.config.RedisConfig;

@SpringBootApplication(scanBasePackages = {"com.Hqm.MyUser","com.Hqm.common"})
@Import(RedisConfig.class)
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
