package com.urlshortener.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter implements Filter {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, 
                        FilterChain chain) throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        
        long startTime = System.currentTimeMillis();
        
        // Generate or use existing request ID
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString().substring(0, 8);
        }
        response.setHeader(REQUEST_ID_HEADER, requestId);
        
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String clientIp = getClientIp(request);
        
        // Skip logging for health checks and static resources
        boolean shouldLog = !uri.startsWith("/actuator") && 
                           !uri.startsWith("/swagger") && 
                           !uri.startsWith("/api-docs") &&
                           !uri.equals("/favicon.ico");
        
        if (shouldLog) {
            log.info("[{}] {} {} - Client: {}", requestId, method, uri, clientIp);
        }
        
        try {
            chain.doFilter(servletRequest, servletResponse);
        } finally {
            if (shouldLog) {
                long duration = System.currentTimeMillis() - startTime;
                int status = response.getStatus();
                log.info("[{}] {} {} - Status: {} - Duration: {}ms", 
                        requestId, method, uri, status, duration);
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
