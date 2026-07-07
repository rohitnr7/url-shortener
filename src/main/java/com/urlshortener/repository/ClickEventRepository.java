package com.urlshortener.repository;

import com.urlshortener.model.ClickEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {

    List<ClickEvent> findByShortCodeOrderByClickedAtDesc(String shortCode);

    long countByShortCode(String shortCode);

    long countByUrlId(Long urlId);

    @Query("SELECT COUNT(c) FROM ClickEvent c WHERE c.shortCode = :shortCode AND c.clickedAt > :since")
    long countClicksSince(@Param("shortCode") String shortCode, @Param("since") Instant since);

    @Query("SELECT c.referrer, COUNT(c) FROM ClickEvent c WHERE c.shortCode = :shortCode " +
           "AND c.referrer IS NOT NULL GROUP BY c.referrer ORDER BY COUNT(c) DESC")
    List<Object[]> getTopReferrers(@Param("shortCode") String shortCode);

    @Query("SELECT c.country, COUNT(c) FROM ClickEvent c WHERE c.shortCode = :shortCode " +
           "AND c.country IS NOT NULL GROUP BY c.country ORDER BY COUNT(c) DESC")
    List<Object[]> getClicksByCountry(@Param("shortCode") String shortCode);

    @Query("SELECT c.deviceType, COUNT(c) FROM ClickEvent c WHERE c.shortCode = :shortCode " +
           "AND c.deviceType IS NOT NULL GROUP BY c.deviceType")
    List<Object[]> getClicksByDevice(@Param("shortCode") String shortCode);

    @Query("SELECT c.browser, COUNT(c) FROM ClickEvent c WHERE c.shortCode = :shortCode " +
           "AND c.browser IS NOT NULL GROUP BY c.browser ORDER BY COUNT(c) DESC")
    List<Object[]> getClicksByBrowser(@Param("shortCode") String shortCode);

    @Query(value = "SELECT DATE(clicked_at) as date, COUNT(*) as clicks FROM click_events " +
                   "WHERE short_code = :shortCode AND clicked_at > :since " +
                   "GROUP BY DATE(clicked_at) ORDER BY date", nativeQuery = true)
    List<Object[]> getDailyClicks(@Param("shortCode") String shortCode, @Param("since") Instant since);
}
