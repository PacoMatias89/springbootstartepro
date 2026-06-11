# Spring Boot Starter Pro

A production-ready Java 21 + Spring Boot 3.x boilerplate with JWT authentication, PostgreSQL, Flyway migrations, OpenAPI docs, and integration tests via Testcontainers.

---

## Quick Start

### Prerequisites

- Docker + Docker Compose
- Java 21 (for local development only)
- Maven 3.9+ (for local development only)

### 1. Configure environment

```bash
cp .env.example .env
# Edit .env and set at minimum:
#   DB_PASSWORD, JWT_SECRET (min 32 chars, use: openssl rand -base64 64)
```

### 2. Run with Docker Compose

```bash
docker-compose up --build
```

The API will be available at `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run locally (without Docker)

Start a PostgreSQL 16 instance (or use `docker-compose up db`), then:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/starterpro
export DB_USERNAME=starterpro
export DB_PASSWORD=starterpro
export JWT_SECRET=<your-secret>

./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## Running Tests

Tests use Testcontainers and spin up a real PostgreSQL 16 container automatically. Docker must be running.

```bash
./mvnw test
```

---

## API Overview

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | Public | Register a new account |
| POST | `/api/auth/login` | Public | Get access + refresh tokens |
| POST | `/api/auth/refresh` | Public | Exchange refresh token for new pair |
| POST | `/api/auth/logout` | Public | Revoke refresh token |
| GET | `/api/products` | USER / ADMIN | Paginated product list |
| GET | `/api/products/{id}` | USER / ADMIN | Get single product |
| POST | `/api/products` | ADMIN only | Create product |
| PUT | `/api/products/{id}` | ADMIN only | Update product |
| DELETE | `/api/products/{id}` | ADMIN only | Delete product |

---

## Renaming the Domain

To replace `com.starterpro` with your own package (e.g. `com.acme.myapp`):

```bash
# Rename package directories
find src -type d -name "starterpro" | while read dir; do
  newdir="${dir/starterpro/myapp}"
  mkdir -p "$newdir"
  mv "$dir"/* "$newdir"/
  rmdir "$dir"
done

# Update all Java imports
find src -name "*.java" -exec sed -i 's/com\.starterpro/com.acme.myapp/g' {} +

# Update pom.xml
sed -i 's/com\.starterpro/com.acme.myapp/g' pom.xml
sed -i 's/<artifactId>spring-boot-starter-pro<\/artifactId>/<artifactId>myapp<\/artifactId>/' pom.xml
```

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/starterpro` | JDBC connection URL |
| `DB_USERNAME` | `starterpro` | PostgreSQL user |
| `DB_PASSWORD` | `starterpro` | PostgreSQL password (**change in production**) |
| `JWT_SECRET` | *(none — must set)* | HMAC-SHA256 signing key (min 32 chars) |
| `JWT_ACCESS_EXPIRATION_MS` | `900000` | Access token TTL (15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` | Refresh token TTL (7 days) |
| `SERVER_PORT` | `8080` | HTTP port |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Comma-separated allowed origins |
| `DB_HOST` | `db` | Docker: PostgreSQL host |
| `DB_PORT` | `5432` | Docker: PostgreSQL port |
| `DB_NAME` | `starterpro` | Database name |

---

## Generating Documentation

With the application running:

```bash
python3 docs/generate-docs.py --base-url http://localhost:8080
# Output: DOCUMENTATION.md
```

---

## Profiles

| Profile | Use case |
|---------|----------|
| `dev` | Local development — verbose SQL + debug logging |
| `docker` | Docker Compose — reads DB_HOST env var |
| `test` | Integration tests — Testcontainers PostgreSQL |

---

## Design Decisions

- **MapStruct over manual mappers** — compile-time safety, zero reflection at runtime.
- **Refresh token rotation** — each refresh issues a new token pair and revokes the old one, limiting the blast radius if a token is leaked.
- **SHA-256 hash of refresh tokens in the DB** — the raw opaque token value is never persisted; only its hash is stored, so a DB leak doesn't expose valid tokens.
- **BCrypt cost 12** — balances security (brute-force resistance) and latency (~200 ms on modern hardware). Increase to 13–14 if latency budget allows.
- **`GET /api/products` requires authentication** — chosen over public access to prevent data scraping; change `authenticated()` to `permitAll()` in `SecurityConfig` if a public catalogue is desired.
- **Rate limiting not implemented** — to add Bucket4j-based rate limiting, insert a servlet filter before `JwtAuthFilter` in `SecurityConfig`. See the `SecurityConfig` bean order comment as the extension point.
- **No `@Autowired` on fields** — all dependencies are injected via constructors for testability and explicit dependency declaration (DIP).

---

## Security Notes

- Set `JWT_SECRET` to a high-entropy random value in production (`openssl rand -base64 64`).
- `CORS_ALLOWED_ORIGINS` should be set to your frontend domain only — never use `*` in production.
- Review and tighten the CSP header in `SecurityConfig` for your specific frontend needs.
- Passwords are hashed with BCrypt (cost 12) and never logged.
- Refresh tokens are stored as SHA-256 hashes — the plaintext token is only ever sent over the wire.
