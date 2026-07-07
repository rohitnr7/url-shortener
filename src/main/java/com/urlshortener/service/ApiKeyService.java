package com.urlshortener.service;

import com.urlshortener.dto.ApiKeyResponse;
import com.urlshortener.dto.CreateApiKeyRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.model.ApiKey;
import com.urlshortener.model.Url;
import com.urlshortener.repository.ApiKeyRepository;
import com.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final UrlRepository urlRepository;
    
    @Value("${app.base-url}")
    private String baseUrl;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public ApiKeyResponse createApiKey(CreateApiKeyRequest request) {
        String key = generateApiKey();
        
        ApiKey apiKey = ApiKey.builder()
                .apiKey(key)
                .name(request.getName())
                .build();
        
        apiKey = apiKeyRepository.save(apiKey);
        log.info("Created new API key: {} (name: {})", maskKey(key), request.getName());
        
        return ApiKeyResponse.builder()
                .apiKey(key) // Only show full key on creation
                .name(apiKey.getName())
                .createdAt(apiKey.getCreatedAt())
                .isActive(apiKey.getIsActive())
                .rateLimitPerMinute(apiKey.getRateLimitPerMinute())
                .message("Store this API key securely. It will not be shown again.")
                .build();
    }

    @Transactional(readOnly = true)
    public Optional<ApiKey> validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            return Optional.empty();
        }
        return apiKeyRepository.findByApiKeyAndIsActiveTrue(apiKey);
    }

    @Transactional
    public void recordApiKeyUsage(String apiKey) {
        apiKeyRepository.updateLastUsedAt(apiKey, Instant.now());
    }

    @Transactional(readOnly = true)
    public List<UrlResponse> getUrlsByApiKey(String apiKey) {
        // Validate API key first
        apiKeyRepository.findByApiKeyAndIsActiveTrue(apiKey)
                .orElseThrow(() -> new InvalidUrlException("Invalid or inactive API key"));
        
        return urlRepository.findByApiKeyOrderByCreatedAtDesc(apiKey).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void revokeApiKey(String apiKey) {
        ApiKey key = apiKeyRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new InvalidUrlException("API key not found"));
        
        key.setIsActive(false);
        apiKeyRepository.save(key);
        log.info("Revoked API key: {}", maskKey(apiKey));
    }

    private String generateApiKey() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return "usk_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String maskKey(String key) {
        if (key == null || key.length() < 10) return "***";
        return key.substring(0, 8) + "..." + key.substring(key.length() - 4);
    }

    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .originalUrl(url.getOriginalUrl())
                .createdAt(url.getCreatedAt())
                .expiresAt(url.getExpiresAt())
                .clickCount(url.getClickCount())
                .isActive(url.getIsActive())
                .build();
    }
}
