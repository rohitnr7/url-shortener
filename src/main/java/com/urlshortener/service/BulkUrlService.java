package com.urlshortener.service;

import com.urlshortener.dto.BulkCreateRequest;
import com.urlshortener.dto.BulkCreateResponse;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkUrlService {

    private final UrlService urlService;

    public BulkCreateResponse createBulkUrls(BulkCreateRequest request, String clientIp) {
        List<UrlResponse> successful = new ArrayList<>();
        List<BulkCreateResponse.FailedUrl> failed = new ArrayList<>();

        for (CreateUrlRequest urlRequest : request.getUrls()) {
            try {
                UrlResponse response = urlService.createShortUrl(urlRequest, clientIp);
                successful.add(response);
            } catch (Exception e) {
                log.warn("Failed to create short URL for {}: {}", urlRequest.getUrl(), e.getMessage());
                failed.add(BulkCreateResponse.FailedUrl.builder()
                        .url(urlRequest.getUrl())
                        .error(e.getMessage())
                        .build());
            }
        }

        log.info("Bulk create completed: {} successful, {} failed", 
                successful.size(), failed.size());

        return BulkCreateResponse.builder()
                .totalRequested(request.getUrls().size())
                .successCount(successful.size())
                .failureCount(failed.size())
                .successful(successful)
                .failed(failed.isEmpty() ? null : failed)
                .build();
    }
}
