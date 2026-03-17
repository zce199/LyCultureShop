package com.Hqm.gateway.filter;


import com.Hqm.common.result.Result;
import com.Hqm.common.utils.JwtUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
/**
 * @author: Hqm
 * @date: 2026/1/11 23:40
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /**
     * 白名单（不需要 Token 的接口）
     */
    private static final List<String> WHITELIST = List.of(
            "/api/user/login-password/**",
            "/api/user/login-code/**",
            "/api/user/register/**",
            "/api/user/send-code/**",
            "/api/category/level1/**",
            "/api/category/children/**",
            "/api/product/list/**",
            "/api/file/preview/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // ===== 1. 放行白名单 =====
        for (String pattern : WHITELIST) {
            if (PATH_MATCHER.match(pattern, path)) {
                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-Gateway-Request", "true")
                        .build();
                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            }
        }

        // ===== 2. 获取 Token =====
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange.getResponse(), "缺少或无效校验码");
        }

        String token = authHeader.substring(7);

        try {
            // ===== 3. 校验 Token =====
            if (!jwtUtil.validateToken(token)) {
                return unauthorized(exchange.getResponse(), "Token 无效或已过期");
            }

            // ===== 4. 解析用户信息 =====
            Long userId = jwtUtil.getUserId(token);
            String email = jwtUtil.getEmail(token);
            Integer role = jwtUtil.getRole(token);

            // ===== 5. 向下游服务透传用户信息 =====
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header("X-User-Id", String.valueOf(userId))
                    .header("X-User-Email", email)
                    .header("X-User-Role", String.valueOf(role))
                    .header("X-Gateway-Request", "true")
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return unauthorized(exchange.getResponse(), "Token 已过期");
        } catch (Exception e) {
            return unauthorized(exchange.getResponse(), "Token 校验失败");
        }
    }

    /**
     * 未授权返回
     */
    private Mono<Void> unauthorized(ServerHttpResponse response, String message) {

        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Result<Void> result = Result.fail(2001, message);

        byte[] body;

        try {
            body = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            body = "{\"code\":2001,\"message\":\"系统错误\"}"
                    .getBytes(StandardCharsets.UTF_8);
        }

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body))
        );
    }

    /**
     * 过滤器执行顺序（越小越先执行）
     */
    @Override
    public int getOrder() {
        return -1;
    }
}
