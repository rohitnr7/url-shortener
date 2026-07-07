package com.urlshortener.service;

import com.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlCleanupService {

    private final UrlRepository urlRepository;

    /**
     * Scheduled task to deactivate expired URLs.
     * Runs every hour.
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    @Transactional
    public void cleanupExpiredUrls() {
        log.info("Starting expired URL cleanup...");
        
        int deactivatedCount = urlRepository.deactivateExpiredUrls(Instant.now());
        
        if (deactivatedCount > 0) {
            log.info("Deactivated {} expired URLs", deactivatedCount);
        } else {
            log.debug("No expired URLs found");
        }
    }

    /**
     * Manual trigger for cleanup (can be called via admin endpoint).
     */
    @Transactional
    public int triggerCleanup() {
        return urlRepository.deactivateExpiredUrls(Instant.now());
    }
}
