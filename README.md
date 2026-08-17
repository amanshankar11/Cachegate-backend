# CacheGate backend

Java 17 / Spring Boot backend for project-scoped caching and rate limiting.

Start PostgreSQL and Redis with `docker compose up -d`, then run `mvn spring-boot:run` once Maven is installed.

## Implemented API

- `POST /auth/signup` and `POST /auth/login` return a signed JWT.
- `POST /projects`, `GET /projects`, and API-key create/revoke endpoints require `Authorization: Bearer <JWT>`.
- Cache endpoints (`GET`, `PUT`, `DELETE /cache/{key}`) require a cache `X-API-Key`; cache misses call the registered project callback URL.
- `POST /ratelimit/check` requires a rate-limiter `X-API-Key` and applies an atomic Redis token bucket. Windows accept `30s`, `1m`, or `1h`.

API keys are shown only at creation time and only their SHA-256 hashes are stored. Redis keys are prefixed with the project ID for tenant isolation.

## Security roadmap

- Add dedicated brute-force protection to `POST /auth/login`: IP/email attempt limits, temporary backoff, and audit logging. The project API-key rate limiter does not currently protect this public endpoint.
