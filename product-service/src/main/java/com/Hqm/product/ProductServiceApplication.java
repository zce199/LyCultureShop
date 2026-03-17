package com.Hqm.product;

import com.Hqm.common.config.RedisConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * @author: Hqm
 * @date: 2026/1/9 11:15
 */


@SpringBootApplication(scanBasePackages ={ "com.Hqm.product","com.Hqm.common"})
@Import(RedisConfig.class)
@MapperScan("com.Hqm.product.mapper")
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
