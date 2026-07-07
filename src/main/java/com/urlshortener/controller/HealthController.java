package com.urlshortener.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    private final DataSource dataSource;

    @GetMapping
    @Operation(summary = "Health check", description = "Returns the health status of the service")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("timestamp", Instant.now());
        health.put("service", "url-shortener");
        
        // Check database
        health.put("database", checkDatabase());
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/ready")
    @Operation(summary = "Readiness check", description = "Returns whether the service is ready to accept traffic")
    public ResponseEntity<Map<String, Object>> ready() {
        Map<String, Object> ready = new LinkedHashMap<>();
        
        boolean dbReady = "UP".equals(checkDatabase().get("status"));
        
        ready.put("ready", dbReady);
        ready.put("timestamp", Instant.now());
        
        if (dbReady) {
            return ResponseEntity.ok(ready);
        } else {
            ready.put("reason", "Database not available");
            return ResponseEntity.status(503).body(ready);
        }
    }

    @GetMapping("/live")
    @Operation(summary = "Liveness check", description = "Returns whether the service is alive")
    public ResponseEntity<Map<String, Object>> live() {
        Map<String, Object> live = new LinkedHashMap<>();
        live.put("alive", true);
        live.put("timestamp", Instant.now());
        return ResponseEntity.ok(live);
    }

    private Map<String, String> checkDatabase() {
        Map<String, String> dbStatus = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            if (conn.isValid(2)) {
                dbStatus.put("status", "UP");
            } else {
                dbStatus.put("status", "DOWN");
                dbStatus.put("error", "Connection invalid");
            }
        } catch (Exception e) {
            dbStatus.put("status", "DOWN");
            dbStatus.put("error", e.getMessage());
        }
        return dbStatus;
    }
}
