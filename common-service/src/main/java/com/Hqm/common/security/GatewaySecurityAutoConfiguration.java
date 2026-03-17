package com.Hqm.common.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(GatewaySecurityFilter.class)
@EnableConfigurationProperties(GatewaySecurityProperties.class)
@ConditionalOnProperty(prefix = "gateway.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GatewaySecurityAutoConfiguration {

    @Bean
    public GatewaySecurityFilter gatewaySecurityFilter(GatewaySecurityProperties properties,
                                                       com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        return new GatewaySecurityFilter(properties, objectMapper);
    }

    @Bean
    public FilterRegistrationBean<GatewaySecurityFilter> gatewaySecurityFilterRegistration(
            GatewaySecurityFilter filter) {
        FilterRegistrationBean<GatewaySecurityFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.setOrder(-100);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
