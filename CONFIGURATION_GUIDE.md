# Trading Education Platform - Configuration Guide

## Overview
This document explains the enhanced Spring Boot configuration for the Trading Education Platform backend, including all profiles (dev, staging, prod) and required environment variables.

---

## Environment Variables Reference

### Database Configuration
```bash
DB_HOST=localhost              # PostgreSQL host
DB_PORT=5432                   # PostgreSQL port
DB_NAME=trading_platform       # Database name
DB_USER=postgres               # Database username
DB_PASSWORD=password           # Database password
```

### Redis Configuration
```bash
REDIS_HOST=localhost           # Redis host
REDIS_PORT=6379               # Redis port
REDIS_PASSWORD=               # Redis password (optional)
```

### JWT Configuration
```bash
JWT_SECRET=your-256-bit-secret-key-here  # Min 256 bits for HS256
```

### Mail Configuration (Email Notifications)
```bash
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

### Server Configuration
```bash
SERVER_PORT=8080              # Application port
ALLOWED_ORIGINS=https://yourdomain.com  # CORS origins
```

### Admin Server (Monitoring)
```bash
ADMIN_URL=http://localhost:8090  # Spring Boot Admin URL
```

---

## Profile-Specific Configuration

### Development Profile (`dev`)
**Activation:** Default profile
**Use Case:** Local development with hot reload

**Features:**
- ✅ SQL query logging enabled
- ✅ DevTools hot reload enabled
- ✅ Full stack traces shown
- ✅ Swagger UI accessible at `/swagger-ui.html`
- ✅ H2 console enabled (if H2 added)
- ✅ CORS: localhost:3000, localhost:5173, localhost:8080

**Enable:**
```bash
spring.profiles.active=dev
```

---

### Staging Profile (`staging`)
**Use Case:** Pre-production testing

**Features:**
- ✅ Production-like configuration
- ✅ Detailed error messages (for debugging)
- ✅ Full metrics available
- ✅ Health checks with details
- ✅ File logging enabled
- ✅ Connection pool: 25 max, 8 min

**Enable:**
```bash
spring.profiles.active=staging
```

---

### Production Profile (`prod`)
**Use Case:** Production deployment

**Features:**
- ✅ No SQL query logging
- ✅ Minimal error details (security)
- ✅ Optimized database connection pool (30 max)
- ✅ Only essential actuator endpoints
- ✅ Health checks hidden unless authorized
- ✅ Compressed response (1KB+)
- ✅ HTTP/2 enabled
- ✅ Large file logging (50MB rotation)

**Enable:**
```bash
spring.profiles.active=prod
```

---

## Configuration Details

### 1. Database Configuration
```yaml
datasource:
  url: jdbc:postgresql://localhost:5432/trading_platform
  hikari:
    maximum-pool-size: 20    # Max connections
    minimum-idle: 5          # Min idle connections
    connection-timeout: 30s  # Connection timeout
    idle-timeout: 10 min     # Close idle after 10 min
    max-lifetime: 30 min     # Close connection after 30 min
```

**Key Features:**
- HikariCP connection pooling (fastest)
- Batch processing enabled (20 inserts/updates)
- JSONB type support via Hypersistence Utils
- Statement caching

---

### 2. JPA/Hibernate Configuration
```yaml
jpa:
  hibernate:
    ddl-auto: validate  # Production: validate, Dev: update
  properties:
    hibernate:
      jdbc.batch_size: 20          # Batch inserts/updates
      format_sql: true              # Pretty print SQL
      use_sql_comments: true        # Add SQL comments
      order_inserts: true           # Optimize insert order
      order_updates: true           # Optimize update order
```

**Best Practices:**
- `validate` for production (no auto DDL)
- `update` for development
- `create-drop` for testing only

---

### 3. Redis Caching
```yaml
cache:
  type: redis
  redis:
    time-to-live: 5 minutes  # Cache expiry
```

**Use Cases:**
- User authentication tokens
- Market price data
- Trading signals cache
- User portfolio snapshots

---

### 4. Mail Configuration
```yaml
mail:
  host: smtp.gmail.com
  port: 587
  properties:
    smtp:
      auth: true
      starttls.enable: true
```

**Use Cases:**
- User registration verification
- Password reset emails
- Trade execution confirmations
- Portfolio alerts

---

### 5. Task Scheduling (Quartz)
```yaml
quartz:
  job-store-type: jdbc  # Persist jobs in database
  properties:
    threadCount: 5      # Scheduler threads
```

**Scheduled Tasks:**
- Market data updates (5s)
- Signal generation (1min)
- Report generation
- Cleanup jobs

---

### 6. Actuator & Monitoring
```yaml
management:
  endpoints.web.exposure.include:
    - health      # Application health status
    - info        # App info
    - metrics     # Performance metrics
    - prometheus  # Prometheus metrics format
```

**Monitoring URLs:**
- `GET /actuator/health` - Health status
- `GET /actuator/metrics` - Available metrics
- `GET /actuator/prometheus` - Prometheus format

---

### 7. Logging Configuration
```yaml
logging:
  level:
    root: INFO
    com.tradingplatform: DEBUG
    org.hibernate.SQL: DEBUG
  pattern: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/trading-platform.log
    max-size: 10MB
    max-history: 30  # Keep 30 days of logs
```

**Log Files:**
- Development: `logs/trading-platform.log`
- Production: `/var/log/trading-platform/trading-platform.log`

---

### 8. Trading Platform Custom Settings
```yaml
trading:
  initial-balance: 100,000.00    # Starting balance for users
  max-balance: 1,000,000.00      # Maximum portfolio value
  commission-rate: 0.001         # 0.1% commission
  slippage-rate: 0.002           # 0.2% price slippage
  market:
    open-hour: 9                 # 9 AM
    close-hour: 16               # 4 PM
    timezone: America/New_York
  risk-management:
    max-daily-loss: 0.05         # 5% max loss per day
    stop-loss-percentage: 0.02   # 2% stop loss
    take-profit-percentage: 0.05 # 5% take profit
```

---

### 9. CORS Configuration
```yaml
cors:
  allowed-origins: http://localhost:3000,http://localhost:5173
  allowed-methods: GET,POST,PUT,DELETE,OPTIONS
  allowed-headers: '*'
  allow-credentials: true
  max-age: 3600  # Preflight cache 1 hour
```

---

### 10. Server Configuration
```yaml
server:
  port: 8080
  servlet.context-path: /api    # Base path: /api/...
  compression:
    enabled: true               # Gzip compression
    min-response-size: 1KB      # Compress responses > 1KB
  http2.enabled: true           # HTTP/2 protocol
  tomcat:
    threads.max: 200            # Max worker threads
    max-connections: 10000      # Max concurrent connections
```

---

## Docker Environment Setup

Create `.env` file for Docker Compose:

```bash
# .env
SPRING_PROFILES_ACTIVE=prod
DB_HOST=postgres
DB_PORT=5432
DB_NAME=trading_platform
DB_USER=postgres
DB_PASSWORD=secure_password
REDIS_HOST=redis
REDIS_PORT=6379
JWT_SECRET=your-256-bit-secret-key-here
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=app-password
ALLOWED_ORIGINS=https://yourdomain.com
SERVER_PORT=8080
```

---

## Health Checks & Startup

### Liveness Probe
```bash
curl http://localhost:8080/actuator/health/liveness
```

### Readiness Probe
```bash
curl http://localhost:8080/actuator/health/readiness
```

### Full Health
```bash
curl http://localhost:8080/actuator/health
```

---

## Performance Tuning Tips

### For High Traffic (>1000 req/s)
```yaml
datasource.hikari:
  maximum-pool-size: 40
  minimum-idle: 15
quartz.properties.threadCount: 10
server.tomcat.threads.max: 500
```

### For Memory Optimization
```bash
-Xmx512m -Xms256m  # JVM heap size
```

### For Database Optimization
```yaml
jpa.properties.hibernate:
  jdbc.batch_size: 50      # Larger batch
  query.in_clause_parameter_padding: true  # Better query caching
```

---

## Troubleshooting

### Issue: Database Connection Timeout
```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Verify credentials in .env
echo $DB_HOST
echo $DB_USER
```

### Issue: Redis Connection Error
```bash
# Check Redis is running
docker ps | grep redis

# Test Redis connection
redis-cli ping  # Should return PONG
```

### Issue: JWT Token Not Working
```bash
# Verify JWT_SECRET is set (min 256 bits)
echo $JWT_SECRET | wc -c  # Should be > 256
```

### Issue: High Memory Usage
```bash
# Check log levels - reduce DEBUG to INFO
# Reduce connection pool size
# Enable query caching
```

---

## Security Checklist

- ✅ JWT_SECRET is strong and 256+ bits
- ✅ HTTPS enabled in production
- ✅ CORS origins restricted to trusted domains
- ✅ SQL logs disabled in production
- ✅ Error details hidden in production
- ✅ Actuator endpoints restricted to health/metrics
- ✅ Database user has minimal required permissions
- ✅ Redis authentication enabled (if exposed)

---

## Next Steps

1. **Create Configuration Classes:**
   - `JwtConfig` - JWT token management
   - `SecurityConfig` - Spring Security configuration
   - `WebConfig` - CORS, message converters
   - `CacheConfig` - Redis caching strategy

2. **Create Entity Models:**
   - `User` - Platform users
   - `Stock` - Stock information
   - `Portfolio` - User portfolios
   - `Trade` - Trade records
   - `Order` - Stock orders

3. **Create Repositories:**
   - `UserRepository`
   - `StockRepository`
   - `PortfolioRepository`
   - `TradeRepository`
   - `OrderRepository`

4. **Create Services:**
   - `AuthenticationService`
   - `TradingService`
   - `PriceUpdateService`
   - `SignalGenerationService`

---

**Last Updated:** January 25, 2026
**Version:** 1.0
