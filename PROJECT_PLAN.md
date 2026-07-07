# URL Shortener Service - Project Plan

## 📋 Assignment Overview

**Objective**: Build a production-grade URL Shortener service using AI-assisted engineering while demonstrating engineering judgment and ownership.

**Timeline**: 2-3 days

**Key Principle**: AI assists within tasks; Engineer owns execution and quality.

---

## 🎯 Core Requirements

| Requirement | Description |
|-------------|-------------|
| Requirement Understanding | Interpret intent, identify ambiguity, normalize into clear engineering problems |
| Task Decomposition | Convert high-level requirements into actionable tasks with dependencies |
| Codebase Reasoning | Identify impacted modules/services/APIs/data flows |
| AI-Assisted Execution | Use AI for implementation, debugging, testing, documentation |
| Engineering Output | Production-quality code, APIs, tests, and documentation |
| Validation & Risk Control | Identify risks, trade-offs, and define safety guardrails |
| Controlled Oversight | Engineer leads execution and approves all outputs |

---

## 🏗️ Architecture Overview

### Tech Stack (Selected)

| Component | Technology | Rationale |
|-----------|------------|-----------|
| Backend | **Java 17 + Spring Boot 3.x** | Enterprise-grade, robust ecosystem |
| Database | **PostgreSQL** | ACID compliance, excellent for analytics |
| Cache | **Redis** | Fast URL lookups, analytics counters |
| Build Tool | **Maven** | Dependency management, standard |
| API Format | REST with OpenAPI | Standard, well-documented |
| Testing | **JUnit 5 + Mockito** | Comprehensive test coverage |
| Documentation | **SpringDoc OpenAPI** | Auto-generated Swagger UI |
| Containerization | **Docker + Docker Compose** | Local development |

### System Components

```
┌─────────────────────────────────────────────────────────────────┐
│                        URL Shortener System                      │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐       │
│  │   API Layer  │───▶│   Service    │───▶│   Database   │       │
│  │   (REST)     │    │   Layer      │    │   (Postgres) │       │
│  └──────────────┘    └──────────────┘    └──────────────┘       │
│         │                   │                    │               │
│         │                   ▼                    │               │
│         │            ┌──────────────┐            │               │
│         └───────────▶│    Cache     │◀───────────┘               │
│                      │   (Redis)    │                            │
│                      └──────────────┘                            │
│                             │                                    │
│                             ▼                                    │
│                      ┌──────────────┐                            │
│                      │  Analytics   │                            │
│                      │   Service    │                            │
│                      └──────────────┘                            │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📅 Phase-Wise Implementation Plan

### Phase 1: Foundation (Day 1 - Morning)
**Goal**: Project setup and core infrastructure

| Task | Description | Deliverable |
|------|-------------|-------------|
| 1.1 | Initialize project structure | package.json, folder structure |
| 1.2 | Setup development environment | Docker compose, env configs |
| 1.3 | Configure database schema | Migrations, models |
| 1.4 | Setup testing framework | Test configuration, sample tests |
| 1.5 | Setup linting & formatting | ESLint/Prettier configs |

**Acceptance Criteria**:
- [ ] Project runs locally
- [ ] Database connects successfully
- [ ] Tests can execute

---

### Phase 2: Core APIs - Greenfield Scenario (Day 1 - Afternoon)
**Goal**: Implement primary URL shortening functionality

| Task | Description | Deliverable |
|------|-------------|-------------|
| 2.1 | POST /api/shorten | Create short URL endpoint |
| 2.2 | GET /:shortCode | Redirect to original URL |
| 2.3 | GET /api/urls/:shortCode | Get URL details |
| 2.4 | DELETE /api/urls/:shortCode | Delete short URL |
| 2.5 | Input validation & error handling | Validation middleware |

**API Specifications**:

```
POST /api/shorten
Request:  { "url": "https://example.com/very-long-url", "customAlias": "my-link" (optional) }
Response: { "shortUrl": "http://localhost/abc123", "shortCode": "abc123", "createdAt": "..." }

GET /:shortCode
Response: 302 Redirect to original URL

GET /api/urls/:shortCode
Response: { "originalUrl": "...", "shortCode": "...", "clicks": 0, "createdAt": "..." }
```

**Acceptance Criteria**:
- [ ] Can create short URLs
- [ ] Redirects work correctly
- [ ] Handles invalid URLs gracefully
- [ ] Unit tests passing

---

### Phase 3: Analytics Feature (Day 2 - Morning)
**Goal**: Add click tracking and analytics

| Task | Description | Deliverable |
|------|-------------|-------------|
| 3.1 | Click tracking on redirect | Increment counter, store metadata |
| 3.2 | GET /api/analytics/:shortCode | Analytics endpoint |
| 3.3 | Track: clicks, referrer, user-agent, timestamp | Analytics data model |
| 3.4 | Aggregate statistics | Daily/weekly/monthly stats |

**Analytics Data Model**:
```
ClickEvent {
  id, shortCode, timestamp, 
  ipAddress (hashed), userAgent, 
  referrer, country, device
}
```

**Acceptance Criteria**:
- [ ] Clicks are tracked
- [ ] Analytics endpoint returns accurate data
- [ ] Performance not impacted (async tracking)

---

### Phase 4: Brownfield Scenario - Enhancements (Day 2 - Afternoon)
**Goal**: Refactor and enhance existing code

| Task | Description | Deliverable |
|------|-------------|-------------|
| 4.1 | Add Redis caching | Cache layer for frequent URLs |
| 4.2 | Rate limiting | Prevent abuse |
| 4.3 | URL expiration feature | TTL support |
| 4.4 | Bulk URL shortening | Batch API |
| 4.5 | Code refactoring | Clean architecture patterns |

**Enhancements**:
- Cache hit/miss optimization
- Connection pooling
- Error retry mechanisms
- Logging improvements

**Acceptance Criteria**:
- [ ] Cache improves response times
- [ ] Rate limiting works
- [ ] Existing tests still pass
- [ ] New tests for new features

---

### Phase 5: Ambiguous Requirement Scenario (Day 2 - Evening)
**Goal**: Handle unclear requirements with engineering judgment

**Ambiguous Requirement**: *"Add user support"*

| Clarification | Decision | Rationale |
|---------------|----------|-----------|
| What is "user"? | Optional authentication | Keep simple, add value |
| Scope? | API key based auth | No full user management |
| Features? | Link ownership, private links | Core user value |

**Implementation**:
| Task | Description |
|------|-------------|
| 5.1 | API key generation | Simple auth mechanism |
| 5.2 | Link ownership | Associate URLs with API keys |
| 5.3 | Private links option | Require auth to access stats |
| 5.4 | Document assumptions | Clear rationale |

---

### Phase 6: Reliability & Production Readiness (Day 3 - Morning)
**Goal**: Ensure production-grade quality

| Task | Description | Deliverable |
|------|-------------|-------------|
| 6.1 | Health check endpoints | /health, /ready |
| 6.2 | Graceful shutdown | Handle SIGTERM |
| 6.3 | Request logging | Structured logs |
| 6.4 | Error handling | Global error handler |
| 6.5 | Security hardening | Helmet, CORS, input sanitization |
| 6.6 | Performance testing | Load test results |

**Acceptance Criteria**:
- [ ] Health checks work
- [ ] Handles 1000 req/sec
- [ ] No security vulnerabilities
- [ ] Graceful degradation

---

### Phase 7: Documentation & Delivery (Day 3 - Afternoon)
**Goal**: Complete documentation and final polish

| Task | Description | Deliverable |
|------|-------------|-------------|
| 7.1 | API documentation | OpenAPI/Swagger spec |
| 7.2 | Architecture document | Design decisions, diagrams |
| 7.3 | Setup instructions | README with steps |
| 7.4 | Testing documentation | Test coverage report |
| 7.5 | Final review & cleanup | Code quality check |

---

## 📊 Three Scenario Demonstrations

### Scenario 1: Greenfield (Phase 2)
**Requirement**: Build URL shortening from scratch
- **Decomposition**: API design → Data model → Implementation → Tests
- **Execution**: AI-assisted code generation with human review
- **Validation**: Unit tests, integration tests, manual testing

### Scenario 2: Brownfield (Phase 4)
**Requirement**: Add caching and rate limiting to existing system
- **Decomposition**: Identify impact points → Design changes → Implement → Regression test
- **Execution**: AI helps identify patterns, human ensures compatibility
- **Validation**: Performance benchmarks, existing tests pass

### Scenario 3: Ambiguous (Phase 5)
**Requirement**: "Add user support"
- **Decomposition**: Clarify scope → Document assumptions → Minimal viable approach
- **Execution**: AI suggests options, human makes decisions
- **Validation**: Acceptance criteria defined and met

---

## ⚠️ Risk Assessment & Mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| Short code collision | High | Use crypto-random generation, collision detection |
| Database bottleneck | Medium | Redis caching, connection pooling |
| URL validation bypass | High | Strict validation, URL parsing library |
| Rate limit bypass | Medium | Multiple strategies (IP, API key, fingerprint) |
| Data loss | High | Database backups, transaction handling |

---

## 🔍 Trade-offs & Decisions

| Decision | Trade-off | Rationale |
|----------|-----------|-----------|
| Base62 encoding | Shorter codes vs predictability | Industry standard, good balance |
| Redis for cache | Added complexity vs performance | Essential for production scale |
| PostgreSQL | More setup vs reliability | ACID compliance, analytics queries |
| No full user auth | Limited features vs simplicity | Matches scope, can extend later |

---

## 📁 Project Structure (Java + Spring Boot)

```
url-shortener/
├── src/main/java/com/urlshortener/
│   ├── config/           # Spring configurations (Redis, OpenAPI, Async)
│   ├── controller/       # REST controllers
│   ├── dto/              # Request/Response DTOs
│   ├── exception/        # Custom exceptions & global handler
│   ├── model/            # JPA entities
│   ├── repository/       # Spring Data JPA repositories
│   ├── service/          # Business logic layer
│   ├── util/             # Utility classes (ShortCodeGenerator, etc.)
│   └── UrlShortenerApplication.java  # Main entry point
├── src/main/resources/
│   ├── db/migration/     # Flyway database migrations
│   ├── application.yml   # Main configuration
│   └── application-test.yml  # Test configuration
├── src/test/java/com/urlshortener/
│   ├── controller/       # Controller unit tests
│   ├── service/          # Service unit tests
│   └── integration/      # Integration tests
├── docs/
│   └── architecture.md   # Architecture documentation
├── docker-compose.yml    # PostgreSQL + Redis
├── pom.xml               # Maven dependencies
├── .env.example          # Environment template
└── README.md             # Setup instructions
```

---

## ✅ Final Deliverables Checklist

- [x] Working prototype (runnable end-to-end)
- [x] Architecture overview document (docs/architecture.md)
- [x] Three scenario demonstrations documented
- [x] Setup instructions (README.md)
- [x] Test suite with coverage report
- [x] API documentation (OpenAPI/Swagger)
- [x] Risk assessment and trade-offs documented
- [x] Engineering summary with rationale

## 📊 Implementation Status

| Phase | Description | Status |
|-------|-------------|--------|
| Phase 1 | Foundation (Project setup, DB, Config) | ✅ Complete |
| Phase 2 | Core APIs - Greenfield | ✅ Complete |
| Phase 3 | Analytics Feature | ✅ Complete |
| Phase 4 | Brownfield (Caching, Rate Limiting, Bulk) | ✅ Complete |
| Phase 5 | Ambiguous (API Key Authentication) | ✅ Complete |
| Phase 6 | Reliability (Health, Security, Logging) | ✅ Complete |
| Phase 7 | Documentation & Delivery | ✅ Complete |

---

## 🚀 Getting Started

```bash
# Navigate to project
cd url-shortener

# Start dependencies (PostgreSQL + Redis)
docker-compose up -d

# Build the project
mvn clean package -DskipTests

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/url-shortener-1.0.0-SNAPSHOT.jar

# Run tests
mvn test

# Run tests with coverage
mvn test jacoco:report
```

### Access Points
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

---

## 📝 AI-Assisted Engineering Log

Track AI usage for transparency:

| Task | AI Tool | Usage | Human Review |
|------|---------|-------|--------------|
| Initial setup | Copilot | Boilerplate generation | ✓ Modified configs |
| API implementation | Claude | Code suggestions | ✓ Refactored patterns |
| Test generation | Copilot | Test case generation | ✓ Added edge cases |
| Documentation | Claude | Draft generation | ✓ Technical accuracy |

---

*Document Version: 1.0*  
*Last Updated: 2026-07-03*
