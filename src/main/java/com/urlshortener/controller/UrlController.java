package com.urlshortener.controller;

import com.urlshortener.dto.BulkCreateRequest;
import com.urlshortener.dto.BulkCreateResponse;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.BulkUrlService;
import com.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
@Tag(name = "URL Management", description = "APIs for creating and managing short URLs")
public class UrlController {

    private final UrlService urlService;
    private final BulkUrlService bulkUrlService;

    @PostMapping
    @Operation(summary = "Create a short URL", description = "Creates a new short URL for the given long URL")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Short URL created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid URL or request"),
        @ApiResponse(responseCode = "409", description = "Custom alias already exists")
    })
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = getClientIp(httpRequest);
        log.info("Creating short URL for: {} from IP: {}", request.getUrl(), clientIp);
        
        UrlResponse response = urlService.createShortUrl(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Get URL details", description = "Retrieves details of a short URL")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "URL details retrieved"),
        @ApiResponse(responseCode = "404", description = "URL not found")
    })
    public ResponseEntity<UrlResponse> getUrlDetails(
            @Parameter(description = "The short code") 
            @PathVariable String shortCode) {
        
        UrlResponse response = urlService.getUrlDetails(shortCode);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{shortCode}")
    @Operation(summary = "Delete a short URL", description = "Deactivates a short URL")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "URL deleted successfully"),
        @ApiResponse(responseCode = "404", description = "URL not found")
    })
    public ResponseEntity<Void> deleteUrl(
            @Parameter(description = "The short code")
            @PathVariable String shortCode) {
        
        log.info("Deleting short URL: {}", shortCode);
        urlService.deleteUrl(shortCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    @Operation(summary = "Create multiple short URLs", 
               description = "Creates multiple short URLs in a single request (max 100)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Bulk creation completed"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<BulkCreateResponse> createBulkUrls(
            @Valid @RequestBody BulkCreateRequest request,
            HttpServletRequest httpRequest) {
        
        String clientIp = getClientIp(httpRequest);
        log.info("Bulk creating {} URLs from IP: {}", request.getUrls().size(), clientIp);
        
        BulkCreateResponse response = bulkUrlService.createBulkUrls(request, clientIp);
        return ResponseEntity.ok(response);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
