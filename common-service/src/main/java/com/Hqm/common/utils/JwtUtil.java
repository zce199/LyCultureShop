package com.Hqm.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // 必须 >= 256位 (32字节) 的密钥，建议生产环境使用更复杂的密钥
    private static final String SECRET_KEY = "YOUR_SECURE_SECRET_KEY_1234567890123456_YOUR_SECURE_SECRET_KEY"; 
    private static final long EXPIRATION = 1000 * 60 * 10;

    private Key getSigningKey() {
        // 如果是普通的字符串密钥，可以考虑直接getBytes，但标准做法建议Base64或者足够的长度
        // 如果SECRET_KEY是普通字符串且长度足够，可以使用 Keys.hmacShaKeyFor(SECRET_KEY.getBytes())
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public String generateToken(Long userId, String email, Integer role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserId(String token) {
        return parseToken(token).get("userId", Long.class);
    }

    public String getEmail(String token) {
        return parseToken(token).getSubject();
    }

    public Integer getRole(String token) {
        return parseToken(token).get("role", Integer.class);
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw e;
        } catch (Exception e) {
            return false;
        }
    }
}
