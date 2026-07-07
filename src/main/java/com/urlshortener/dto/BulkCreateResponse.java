package com.urlshortener.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BulkCreateResponse {

    private int totalRequested;
    private int successCount;
    private int failureCount;
    private List<UrlResponse> successful;
    private List<FailedUrl> failed;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailedUrl {
        private String url;
        private String error;
    }
}
