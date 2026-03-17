package com.Hqm.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author: Hqm
 * @date: 2026/1/11 23:31
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = {"com.Hqm.gateway", "com.Hqm.common"})
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
