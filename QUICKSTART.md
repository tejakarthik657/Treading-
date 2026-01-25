# Trading Education Platform - Quick Start Guide

## Prerequisites
- Java 17+
- PostgreSQL 14+
- Redis 7+
- Maven 3.8+
- Docker & Docker Compose (optional, for containerized setup)

---

## Option 1: Local Setup (with Docker Services)

### Step 1: Start Docker Services
```bash
# Copy environment template
cp .env.example .env

# Edit .env with your actual values
nano .env

# Start PostgreSQL and Redis
docker-compose up -d postgres redis pgadmin redis-commander

# Verify services
docker-compose ps
```

### Step 2: Build & Run Application
```bash
# Build project with Maven
./mvnw.cmd clean install

# Run application (dev profile by default)
./mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# Or using Java directly
java -jar target/trading-education-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

### Step 3: Verify Application
```bash
# Check if app is running
curl http://localhost:8080/actuator/health

# Access Swagger UI
# http://localhost:8080/swagger-ui.html

# Access PgAdmin
# http://localhost:5050
# Email: admin@trading.local
# Password: admin

# Access Redis Commander
# http://localhost:8081
```

---

## Option 2: Full Docker Setup (Everything in Containers)

### Create Dockerfile
```dockerfile
# See DOCKERFILE section below for complete file
```

### Build & Run
```bash
# Build Docker image
docker build -t trading-education-backend:latest .

# Start all services
docker-compose -f docker-compose.yml up -d

# Check logs
docker-compose logs -f trading-backend

# Stop all services
docker-compose down
```

---

## Option 3: Development in IDE

### IntelliJ IDEA
1. Open project in IntelliJ
2. Configure JDK: File → Project Structure → JDK (select Java 17)
3. Configure Run Configuration:
   - Click "Add Configuration" → Spring Boot
   - Main class: `com.tradingplatform.TradingEducationPlatformApplication`
   - Active profiles: `dev`
   - VM options: `-Dspring.profiles.active=dev`
4. Click Run ▶

### VS Code
1. Install Extension Pack for Java
2. Create `.vscode/launch.json`:
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Trading Education Platform",
      "request": "launch",
      "mainClass": "com.tradingplatform.TradingEducationPlatformApplication",
      "preLaunchTask": "maven: install",
      "cwd": "${workspaceFolder}",
      "console": "integratedTerminal"
    }
  ]
}
```

---

## Configuration & Customization

### Change Database
Edit `.env`:
```bash
DB_HOST=your-postgres-host
DB_PORT=5432
DB_NAME=your_database
DB_USER=your_user
DB_PASSWORD=your_password
```

### Change Redis Host
Edit `.env`:
```bash
REDIS_HOST=your-redis-host
REDIS_PORT=6379
REDIS_PASSWORD=your_password
```

### Change Server Port
Edit `.env`:
```bash
SERVER_PORT=8080
```

### Change Profile
```bash
# Development (hot reload, verbose logging)
SPRING_PROFILES_ACTIVE=dev

# Staging (production-like, debug features)
SPRING_PROFILES_ACTIVE=staging

# Production (optimized, minimal logging)
SPRING_PROFILES_ACTIVE=prod
```

---

## Accessing the Application

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Swagger API Documentation
```
http://localhost:8080/swagger-ui.html
```

### Metrics & Monitoring
```bash
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

### Database Management (PgAdmin)
```
http://localhost:5050
Email: admin@trading.local
Password: admin
```

### Redis Management (Redis Commander)
```
http://localhost:8081
```

---

## Useful Maven Commands

```bash
# Clean and build
./mvnw.cmd clean install

# Skip tests for faster build
./mvnw.cmd clean install -DskipTests

# Run tests
./mvnw.cmd test

# View dependency tree
./mvnw.cmd dependency:tree

# Check for dependency updates
./mvnw.cmd versions:display-dependency-updates

# Format code (if using spotless)
./mvnw.cmd spotless:apply
```

---

## Troubleshooting

### PostgreSQL Connection Error
```bash
# Check if PostgreSQL container is running
docker-compose ps postgres

# Check logs
docker-compose logs postgres

# Restart service
docker-compose restart postgres
```

### Redis Connection Error
```bash
# Check if Redis container is running
docker-compose ps redis

# Test Redis connection
redis-cli -h localhost -p 6379 ping

# Restart service
docker-compose restart redis
```

### Port Already in Use
```bash
# Find process using port 8080 (Windows)
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <PID> /F

# For other ports, change in .env
SERVER_PORT=8081
```

### Out of Memory Error
```bash
# Increase JVM memory
java -Xmx1024m -Xms512m -jar target/trading-education-backend-0.0.1-SNAPSHOT.jar
```

---

## Database Migration

The application uses Flyway for database migrations.

### Add New Migration
1. Create file: `src/main/resources/db/migration/V{version}__description.sql`
   ```sql
   -- V1.1__Create_users_table.sql
   CREATE TABLE users (
     id BIGSERIAL PRIMARY KEY,
     username VARCHAR(255) NOT NULL UNIQUE,
     email VARCHAR(255) NOT NULL UNIQUE,
     password VARCHAR(255) NOT NULL,
     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
   );
   ```

2. On next startup, Flyway will automatically run the migration

---

## Environment Variables Summary

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile (dev/staging/prod) |
| `SERVER_PORT` | `8080` | Application port |
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `trading_platform` | Database name |
| `DB_USER` | `postgres` | Database username |
| `DB_PASSWORD` | `password` | Database password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `REDIS_PASSWORD` | `` | Redis password |
| `JWT_SECRET` | `...` | JWT signing secret (256+ bits) |
| `MAIL_HOST` | `smtp.gmail.com` | Mail server |
| `MAIL_PORT` | `587` | Mail port |
| `MAIL_USERNAME` | `` | Mail username |
| `MAIL_PASSWORD` | `` | Mail password |
| `ALLOWED_ORIGINS` | `http://localhost:3000` | CORS allowed origins |

---

## Next Steps

After successful startup:

1. **Create Configuration Classes:**
   - Security configuration (JWT, Spring Security)
   - CORS configuration
   - Cache configuration
   - Jackson configuration

2. **Create Entity Models:**
   - User entity
   - Stock entity
   - Portfolio entity
   - Trade entity
   - Order entity

3. **Create Repositories & Services:**
   - User repository & service
   - Authentication service
   - Trading service
   - Price update service

4. **Create REST Controllers:**
   - Auth controller (login, register)
   - User controller
   - Trading controller
   - Stock controller

---

**Last Updated:** January 25, 2026
**Version:** 1.0
