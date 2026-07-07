package com.urlshortener.config;

import com.urlshortener.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;

    @Value("${app.rate-limit.enabled:true}")
    private boolean rateLimitEnabled;

    @Value("${app.rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                            Object handler) {
        if (!rateLimitEnabled) {
            return true;
        }

        // Skip rate limiting for health checks and documentation
        String path = request.getRequestURI();
        if (path.startsWith("/actuator") || path.startsWith("/swagger") || 
            path.startsWith("/api-docs") || path.equals("/favicon.ico")) {
            return true;
        }

        String clientIp = getClientIp(request);
        String key = RATE_LIMIT_PREFIX + clientIp;

        try {
            Long currentCount = redisTemplate.opsForValue().increment(key);
            
            if (currentCount == 1) {
                redisTemplate.expire(key, Duration.ofMinutes(1));
            }

            // Add rate limit headers
            response.setHeader("X-RateLimit-Limit", String.valueOf(requestsPerMinute));
            response.setHeader("X-RateLimit-Remaining", 
                    String.valueOf(Math.max(0, requestsPerMinute - currentCount)));

            if (currentCount > requestsPerMinute) {
                log.warn("Rate limit exceeded for IP: {}", clientIp);
                throw new RateLimitExceededException(
                        "Rate limit exceeded. Maximum " + requestsPerMinute + " requests per minute.");
            }
        } catch (RateLimitExceededException e) {
            throw e;
        } catch (Exception e) {
            // If Redis is down, allow the request but log the error
            log.error("Rate limiting failed, allowing request: {}", e.getMessage());
        }

        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
