package com.urlshortener.controller;

import com.urlshortener.dto.ApiKeyResponse;
import com.urlshortener.dto.CreateApiKeyRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.service.ApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/keys")
@RequiredArgsConstructor
@Tag(name = "API Keys", description = "API key management for authenticated access")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @PostMapping
    @Operation(summary = "Create a new API key", 
               description = "Generates a new API key for authenticated access. Store it securely - it won't be shown again.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "API key created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiKeyResponse> createApiKey(
            @Valid @RequestBody(required = false) CreateApiKeyRequest request) {
        
        if (request == null) {
            request = new CreateApiKeyRequest();
        }
        
        log.info("Creating new API key with name: {}", request.getName());
        ApiKeyResponse response = apiKeyService.createApiKey(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/urls")
    @Operation(summary = "Get URLs by API key", 
               description = "Retrieves all URLs created with the specified API key")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "URLs retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid or missing API key")
    })
    public ResponseEntity<List<UrlResponse>> getUrlsByApiKey(
            @Parameter(description = "API key for authentication")
            @RequestHeader("X-API-Key") String apiKey) {
        
        List<UrlResponse> urls = apiKeyService.getUrlsByApiKey(apiKey);
        return ResponseEntity.ok(urls);
    }

    @DeleteMapping
    @Operation(summary = "Revoke API key", description = "Deactivates an API key")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "API key revoked successfully"),
        @ApiResponse(responseCode = "404", description = "API key not found")
    })
    public ResponseEntity<Void> revokeApiKey(
            @Parameter(description = "API key to revoke")
            @RequestHeader("X-API-Key") String apiKey) {
        
        log.info("Revoking API key");
        apiKeyService.revokeApiKey(apiKey);
        return ResponseEntity.noContent().build();
    }
}
