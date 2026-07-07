package com.urlshortener.repository;

import com.urlshortener.model.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    Optional<Url> findByShortCodeAndIsActiveTrue(String shortCode);

    @Query("SELECT u FROM Url u WHERE u.shortCode = :shortCode AND u.isActive = true " +
           "AND (u.expiresAt IS NULL OR u.expiresAt > :now)")
    Optional<Url> findActiveUrl(@Param("shortCode") String shortCode, @Param("now") Instant now);

    List<Url> findByApiKeyOrderByCreatedAtDesc(String apiKey);

    @Modifying
    @Query("UPDATE Url u SET u.clickCount = u.clickCount + 1 WHERE u.id = :id")
    void incrementClickCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Url u SET u.isActive = false WHERE u.expiresAt < :now AND u.isActive = true")
    int deactivateExpiredUrls(@Param("now") Instant now);

    @Query("SELECT COUNT(u) FROM Url u WHERE u.createdByIp = :ip AND u.createdAt > :since")
    long countByIpSince(@Param("ip") String ip, @Param("since") Instant since);
}
