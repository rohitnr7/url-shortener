# URL Shortener - Architecture Document

## 1. System Overview

The URL Shortener is a production-grade service built with Java 17 and Spring Boot 3.x that provides:
- URL shortening with auto-generated or custom aliases
- Click analytics and tracking
- API key-based authentication
- Rate limiting and caching

## 2. Architecture Diagram

```
                                    ┌─────────────────────────────────────────────────────────────┐
                                    │                    URL Shortener Service                     │
                                    │                                                              │
    ┌──────────┐                    │  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐  │
    │  Client  │───HTTP Request────▶│  │   Filters    │───▶│  Controllers │───▶│   Services   │  │
    │ (Browser │                    │  │ • Logging    │    │ • URL        │    │ • UrlService │  │
    │  / API)  │◀───HTTP Response───│  │ • RateLimit  │    │ • Redirect   │    │ • Analytics  │  │
    └──────────┘                    │  └──────────────┘    │ • Analytics  │    │ • ApiKey     │  │
                                    │                      │ • ApiKey     │    │ • Cleanup    │  │
                                    │                      │ • Health     │    └──────┬───────┘  │
                                    │                      └──────────────┘           │          │
                                    │                                                  │          │
                                    │         ┌───────────────────────────────────────┘          │
                                    │         │                                                   │
                                    │         ▼                                                   │
                                    │  ┌──────────────┐                                          │
                                    │  │ Repositories │                                          │
                                    │  │ (Spring Data │                                          │
                                    │  │     JPA)     │                                          │
                                    │  └──────┬───────┘                                          │
                                    │         │                                                   │
                                    └─────────┼───────────────────────────────────────────────────┘
                                              │
                    ┌─────────────────────────┼─────────────────────────┐
                    │                         │                         │
                    ▼                         ▼                         ▼
            ┌──────────────┐          ┌──────────────┐          ┌──────────────┐
            │  PostgreSQL  │          │    Redis     │          │   Async      │
            │  (Primary    │          │   (Cache &   │          │   Tasks      │
            │   Storage)   │          │  Rate Limit) │          │  (Analytics) │
            └──────────────┘          └──────────────┘          └──────────────┘
```

## 3. Component Details

### 3.1 API Layer (Controllers)

| Controller | Endpoints | Responsibility |
|------------|-----------|----------------|
| `UrlController` | POST /api/urls, GET/DELETE /api/urls/{code} | URL CRUD operations |
| `RedirectController` | GET /{shortCode} | URL redirection |
| `AnalyticsController` | GET /api/analytics/{code} | Click statistics |
| `ApiKeyController` | POST/DELETE /api/keys | API key management |
| `HealthController` | GET /api/health/* | Health checks |

### 3.2 Service Layer

| Service | Responsibility |
|---------|----------------|
| `UrlService` | Core URL shortening logic, validation, CRUD |
| `AnalyticsService` | Click tracking, statistics aggregation |
| `ApiKeyService` | API key generation, validation |
| `BulkUrlService` | Batch URL creation |
| `UrlCleanupService` | Scheduled expiration cleanup |

### 3.3 Data Layer

| Entity | Table | Purpose |
|--------|-------|---------|
| `Url` | `urls` | Short URL mappings |
| `ClickEvent` | `click_events` | Click analytics |
| `ApiKey` | `api_keys` | API authentication |

## 4. Key Design Decisions

### 4.1 Short Code Generation

**Decision**: Base62 encoding with SecureRandom
**Rationale**: 
- 7-character code = 62^7 = 3.5 trillion combinations
- URL-safe characters (a-z, A-Z, 0-9)
- Cryptographically secure random generation

### 4.2 Caching Strategy

**Decision**: Redis with 30-minute TTL for URL lookups
**Rationale**:
- Redirects are read-heavy (high cache hit rate)
- Short TTL balances freshness vs performance
- Cache eviction on URL deletion

### 4.3 Analytics Recording

**Decision**: Asynchronous click tracking via @Async
**Rationale**:
- Redirect latency is critical (user experience)
- Analytics can be eventually consistent
- Prevents analytics failures from blocking redirects

### 4.4 Rate Limiting

**Decision**: Redis-based sliding window per IP
**Rationale**:
- Distributed rate limiting (works across instances)
- Graceful degradation if Redis unavailable
- Configurable limits per environment

## 5. Data Flow

### 5.1 URL Creation Flow

```
Client → POST /api/urls
    → RateLimitInterceptor (check limit)
    → UrlController.createShortUrl()
    → UrlService.createShortUrl()
        → Validate URL format
        → Generate/validate short code
        → Save to PostgreSQL
    → Return UrlResponse
```

### 5.2 Redirect Flow

```
Client → GET /{shortCode}
    → RedirectController.redirect()
    → UrlService.getOriginalUrl()
        → Check Redis cache
        → If miss: query PostgreSQL, cache result
        → Validate not expired
    → AnalyticsService.recordClick() [ASYNC]
        → Parse User-Agent
        → Hash IP address
        → Save ClickEvent
    → Return 302 Redirect
```

## 6. Security Measures

| Measure | Implementation |
|---------|----------------|
| Input Validation | Apache Commons UrlValidator, Bean Validation |
| SQL Injection | Spring Data JPA parameterized queries |
| XSS Protection | Security headers, input sanitization |
| Rate Limiting | Redis-based per-IP throttling |
| IP Privacy | SHA-256 hashing before storage |
| CORS | Configurable allowed origins |
| CSRF | Disabled (stateless REST API) |

## 7. Scalability Considerations

### Horizontal Scaling
- Stateless application design
- External session/cache (Redis)
- Database connection pooling

### Performance Optimizations
- Redis caching for hot URLs
- Async analytics processing
- Database indexes on lookup columns
- Connection pooling

### Estimated Capacity (Single Instance)
- ~1000 redirects/second with caching
- ~100 URL creations/second
- Limited by PostgreSQL write capacity

## 8. Monitoring & Observability

| Aspect | Implementation |
|--------|----------------|
| Health Checks | /api/health, /api/health/ready, /api/health/live |
| Metrics | Spring Actuator + Micrometer |
| Logging | Structured logs with request IDs |
| Tracing | Request ID propagation |

## 9. Failure Modes & Handling

| Failure | Impact | Mitigation |
|---------|--------|------------|
| Redis down | Slower redirects, no rate limiting | Fallback to DB, allow requests |
| PostgreSQL down | Service unavailable | Health check fails, no traffic |
| High load | Slow responses | Rate limiting, circuit breakers |

## 10. Future Enhancements

1. **Geographic Distribution**: CDN for redirects
2. **Advanced Analytics**: Real-time dashboards, exports
3. **URL Preview**: Safe browsing checks, previews
4. **Custom Domains**: Branded short URLs
5. **Webhooks**: Notifications on click milestones
