package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiKeyResponse {

    private String apiKey;
    private String name;
    private Instant createdAt;
    private Instant lastUsedAt;
    private Boolean isActive;
    private Integer rateLimitPerMinute;
    
    // Security note: only show full key on creation
    private String message;
}
