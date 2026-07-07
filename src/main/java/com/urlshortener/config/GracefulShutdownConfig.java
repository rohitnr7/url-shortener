package com.urlshortener.config;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Slf4j
@Configuration
public class GracefulShutdownConfig {

    @PreDestroy
    public void onShutdown() {
        log.info("Initiating graceful shutdown...");
        
        try {
            // Give in-flight requests time to complete
            log.info("Waiting for in-flight requests to complete...");
            TimeUnit.SECONDS.sleep(5);
            
            log.info("Graceful shutdown completed");
        } catch (InterruptedException e) {
            log.warn("Shutdown interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
}
