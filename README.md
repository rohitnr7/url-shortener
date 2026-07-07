# URL Shortener Service

A production-grade URL shortening service built with Java 17 and Spring Boot 3.x, featuring analytics, caching, rate limiting, and comprehensive API documentation.

## 🚀 Features

- **URL Shortening**: Create short URLs with auto-generated or custom aliases
- **Click Analytics**: Track clicks with detailed statistics (device, browser, referrer, etc.)
- **Bulk Operations**: Create up to 100 short URLs in a single request
- **API Key Authentication**: Secure access with API keys
- **Rate Limiting**: Redis-based rate limiting (60 req/min default)
- **Caching**: Redis caching for high-performance URL lookups
- **URL Expiration**: Configurable TTL with automatic cleanup
- **API Documentation**: Auto-generated Swagger/OpenAPI documentation
- **Production Ready**: Health checks, structured logging, graceful shutdown

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Database | PostgreSQL 16 |
| Cache | Redis 7 |
| Build Tool | Maven |
| Documentation | SpringDoc OpenAPI |
| Testing | JUnit 5, Mockito, TestContainers |
| Security | Spring Security |

## 📁 Project Structure

```
url-shortener/
├── src/main/java/com/urlshortener/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST controllers
│   ├── dto/             # Data transfer objects
│   ├── exception/       # Custom exceptions & handlers
│   ├── model/           # JPA entities
│   ├── repository/      # Data access layer
│   ├── service/         # Business logic
│   └── util/            # Utility classes
├── src/main/resources/
│   ├── db/migration/    # Flyway migrations
│   └── application.yml  # Configuration
├── src/test/            # Unit & integration tests
├── docker-compose.yml   # Local development
└── pom.xml              # Dependencies
```

## 🏃 Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### 1. Start Dependencies

```bash
docker-compose up -d
```

This starts PostgreSQL and Redis.

### 2. Build and Run

```bash
# Build the project
mvn clean package -DskipTests

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/url-shortener-1.0.0-SNAPSHOT.jar
```

### 3. Access the Application

| Endpoint | URL |
|----------|-----|
| API Base | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| API Docs | http://localhost:8080/api-docs |
| Health Check | http://localhost:8080/actuator/health |

## 📚 API Reference

### Create Short URL

```bash
POST /api/urls
Content-Type: application/json

{
  "url": "https://www.example.com/very-long-url",
  "customAlias": "mylink",    # optional
  "expiresInDays": 30         # optional, default: 365
}
```

**Response:**
```json
{
  "shortCode": "mylink",
  "shortUrl": "http://localhost:8080/mylink",
  "originalUrl": "https://www.example.com/very-long-url",
  "createdAt": "2024-01-15T10:30:00Z",
  "expiresAt": "2024-02-14T10:30:00Z",
  "clickCount": 0,
  "isActive": true
}
```

### Redirect (Use Short URL)

```bash
GET /{shortCode}

# Example
curl -L http://localhost:8080/mylink
```

### Get URL Details

```bash
GET /api/urls/{shortCode}
```

### Get Analytics

```bash
GET /api/analytics/{shortCode}
```

**Response:**
```json
{
  "shortCode": "mylink",
  "originalUrl": "https://www.example.com",
  "totalClicks": 150,
  "clicksLast24Hours": 25,
  "clicksLast7Days": 80,
  "clicksLast30Days": 150,
  "clicksByDevice": {
    "Desktop": 100,
    "Mobile": 45,
    "Tablet": 5
  },
  "clicksByBrowser": {
    "Chrome": 80,
    "Safari": 40,
    "Firefox": 30
  }
}
```

### Delete URL

```bash
DELETE /api/urls/{shortCode}
```

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## ⚙️ Configuration

Key configuration options in `application.yml`:

```yaml
app:
  base-url: http://localhost:8080    # Base URL for short links
  short-code:
    length: 7                         # Length of generated codes
  url:
    default-expiry-days: 365         # Default URL expiration
  rate-limit:
    enabled: true
    requests-per-minute: 60
```

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_USERNAME` | Database username | postgres |
| `DB_PASSWORD` | Database password | postgres |
| `REDIS_HOST` | Redis host | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `APP_BASE_URL` | Base URL for short links | http://localhost:8080 |

## 🐳 Docker Deployment

```bash
# Build Docker image
docker build -t url-shortener .

# Run with docker-compose (includes all dependencies)
docker-compose --profile app up -d
```

## 📊 Architecture

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Client    │────▶│  Controller │────▶│   Service   │
└─────────────┘     └─────────────┘     └─────────────┘
                                               │
                    ┌──────────────────────────┼──────────────────────────┐
                    │                          │                          │
                    ▼                          ▼                          ▼
             ┌─────────────┐           ┌─────────────┐           ┌─────────────┐
             │    Redis    │           │ PostgreSQL  │           │  Analytics  │
             │   (Cache)   │           │    (DB)     │           │  (Async)    │
             └─────────────┘           └─────────────┘           └─────────────┘
```

## 📝 License

MIT License

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit changes
4. Push to the branch
5. Open a Pull Request
