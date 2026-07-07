package com.urlshortener.service;

import com.urlshortener.dto.AnalyticsResponse;
import com.urlshortener.model.ClickEvent;
import com.urlshortener.model.Url;
import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.util.IpHasher;
import com.urlshortener.util.UserAgentParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ClickEventRepository clickEventRepository;
    private final UrlService urlService;
    private final IpHasher ipHasher;
    private final UserAgentParser userAgentParser;

    @Async
    @Transactional
    public void recordClick(String shortCode, Long urlId, String ipAddress, 
                           String userAgent, String referrer) {
        try {
            UserAgentParser.DeviceInfo deviceInfo = userAgentParser.parse(userAgent);
            
            ClickEvent event = ClickEvent.builder()
                    .urlId(urlId)
                    .shortCode(shortCode)
                    .ipAddressHash(ipHasher.hash(ipAddress))
                    .userAgent(truncate(userAgent, 500))
                    .referrer(truncate(referrer, 500))
                    .deviceType(deviceInfo.deviceType())
                    .browser(deviceInfo.browser())
                    .os(deviceInfo.os())
                    .build();
            
            clickEventRepository.save(event);
            urlService.incrementClickCount(urlId);
            
            log.debug("Recorded click for {}: device={}, browser={}", 
                    shortCode, deviceInfo.deviceType(), deviceInfo.browser());
        } catch (Exception e) {
            log.error("Failed to record click for {}: {}", shortCode, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(String shortCode) {
        Url url = urlService.getUrlEntity(shortCode);
        
        Instant now = Instant.now();
        Instant last24Hours = now.minus(24, ChronoUnit.HOURS);
        Instant last7Days = now.minus(7, ChronoUnit.DAYS);
        Instant last30Days = now.minus(30, ChronoUnit.DAYS);

        return AnalyticsResponse.builder()
                .shortCode(shortCode)
                .originalUrl(url.getOriginalUrl())
                .totalClicks(url.getClickCount())
                .createdAt(url.getCreatedAt())
                .clicksLast24Hours(clickEventRepository.countClicksSince(shortCode, last24Hours))
                .clicksLast7Days(clickEventRepository.countClicksSince(shortCode, last7Days))
                .clicksLast30Days(clickEventRepository.countClicksSince(shortCode, last30Days))
                .clicksByCountry(getClicksByCountry(shortCode))
                .clicksByDevice(getClicksByDevice(shortCode))
                .clicksByBrowser(getClicksByBrowser(shortCode))
                .topReferrers(getTopReferrers(shortCode))
                .dailyClicks(getDailyClicks(shortCode, last30Days))
                .build();
    }

    private Map<String, Long> getClicksByCountry(String shortCode) {
        return clickEventRepository.getClicksByCountry(shortCode).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private Map<String, Long> getClicksByDevice(String shortCode) {
        return clickEventRepository.getClicksByDevice(shortCode).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private Map<String, Long> getClicksByBrowser(String shortCode) {
        return clickEventRepository.getClicksByBrowser(shortCode).stream()
                .limit(5)
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    private List<AnalyticsResponse.ReferrerStats> getTopReferrers(String shortCode) {
        return clickEventRepository.getTopReferrers(shortCode).stream()
                .limit(10)
                .map(row -> AnalyticsResponse.ReferrerStats.builder()
                        .referrer((String) row[0])
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    private List<AnalyticsResponse.DailyStats> getDailyClicks(String shortCode, Instant since) {
        return clickEventRepository.getDailyClicks(shortCode, since).stream()
                .map(row -> AnalyticsResponse.DailyStats.builder()
                        .date(row[0].toString())
                        .clicks(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
