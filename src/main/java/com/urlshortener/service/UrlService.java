package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.ShortCodeAlreadyExistsException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    
    @Value("${app.base-url}")
    private String baseUrl;
    
    @Value("${app.short-code.length:7}")
    private int shortCodeLength;
    
    @Value("${app.url.default-expiry-days:365}")
    private int defaultExpiryDays;

    private static final UrlValidator URL_VALIDATOR = new UrlValidator(
            new String[]{"http", "https"}, UrlValidator.ALLOW_2_SLASHES);

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request, String clientIp) {
        return createShortUrl(request, clientIp, null);
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request, String clientIp, String apiKey) {
        validateUrl(request.getUrl());
        
        String shortCode = generateUniqueShortCode(request.getCustomAlias());
        
        Instant expiresAt = calculateExpiry(request.getExpiresInDays());
        
        Url url = Url.builder()
                .shortCode(shortCode)
                .originalUrl(request.getUrl())
                .expiresAt(expiresAt)
                .createdByIp(clientIp)
                .apiKey(apiKey)
                .build();
        
        url = urlRepository.save(url);
        log.info("Created short URL: {} -> {}", shortCode, request.getUrl());
        
        return mapToResponse(url);
    }

    @Cacheable(value = "urls", key = "#shortCode", unless = "#result == null")
    @Transactional(readOnly = true)
    public String getOriginalUrl(String shortCode) {
        Url url = urlRepository.findActiveUrl(shortCode, Instant.now())
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        
        if (url.isExpired()) {
            throw new UrlExpiredException(shortCode);
        }
        
        return url.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlDetails(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        return mapToResponse(url);
    }

    @CacheEvict(value = "urls", key = "#shortCode")
    @Transactional
    public void deleteUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
        url.setIsActive(false);
        urlRepository.save(url);
        log.info("Deactivated URL: {}", shortCode);
    }

    @Transactional
    public void incrementClickCount(Long urlId) {
        urlRepository.incrementClickCount(urlId);
    }

    @Transactional(readOnly = true)
    public Url getUrlEntity(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }

    private void validateUrl(String url) {
        if (!URL_VALIDATOR.isValid(url)) {
            throw new InvalidUrlException("Invalid URL format: " + url);
        }
    }

    private String generateUniqueShortCode(String customAlias) {
        if (customAlias != null && !customAlias.isBlank()) {
            if (!shortCodeGenerator.isValidShortCode(customAlias)) {
                throw new InvalidUrlException("Custom alias must contain only alphanumeric characters");
            }
            if (customAlias.length() < 4 || customAlias.length() > 20) {
                throw new InvalidUrlException("Custom alias must be between 4 and 20 characters");
            }
            if (urlRepository.existsByShortCode(customAlias)) {
                throw new ShortCodeAlreadyExistsException(customAlias);
            }
            return customAlias;
        }

        String shortCode;
        int attempts = 0;
        do {
            shortCode = shortCodeGenerator.generate(shortCodeLength);
            attempts++;
            if (attempts > 10) {
                throw new RuntimeException("Failed to generate unique short code after 10 attempts");
            }
        } while (urlRepository.existsByShortCode(shortCode));
        
        return shortCode;
    }

    private Instant calculateExpiry(Integer expiresInDays) {
        int days = expiresInDays != null ? expiresInDays : defaultExpiryDays;
        return Instant.now().plus(days, ChronoUnit.DAYS);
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
