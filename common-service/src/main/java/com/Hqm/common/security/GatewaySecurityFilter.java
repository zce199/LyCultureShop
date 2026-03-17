package com.Hqm.common.security;

import com.Hqm.common.exception.StatusCode;
import com.Hqm.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class GatewaySecurityFilter extends OncePerRequestFilter {

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final GatewaySecurityProperties properties;
    private final ObjectMapper objectMapper;

    public GatewaySecurityFilter(GatewaySecurityProperties properties,
                                 ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!properties.isEnabled()) {
            return true;
        }
        if (properties.getWhitelist() == null || properties.getWhitelist().isEmpty()) {
            return false;
        }
        String path = request.getRequestURI();
        for (String pattern : properties.getWhitelist()) {
            if (PATH_MATCHER.match(pattern, path)) {
                return true;
            }
        }
        if (path != null && path.startsWith("/api/")) {
            String trimmedPath = path.substring(4);
            for (String pattern : properties.getWhitelist()) {
                if (PATH_MATCHER.match(pattern, trimmedPath)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader(properties.getHeaderName());
        if (properties.getHeaderValue().equals(header)) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> result = Result.fail(StatusCode.FORBIDDEN);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
