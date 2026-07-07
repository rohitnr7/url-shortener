package com.urlshortener.repository;

import com.urlshortener.model.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByApiKey(String apiKey);

    Optional<ApiKey> findByApiKeyAndIsActiveTrue(String apiKey);

    boolean existsByApiKey(String apiKey);

    @Modifying
    @Query("UPDATE ApiKey a SET a.lastUsedAt = :timestamp WHERE a.apiKey = :apiKey")
    void updateLastUsedAt(@Param("apiKey") String apiKey, @Param("timestamp") Instant timestamp);
}
