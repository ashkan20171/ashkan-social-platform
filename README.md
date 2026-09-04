# Ashkan Social — Java Social Network

A clean-code, privacy-aware social network built with Java 21 and Spring Boot.

## Included features
- Registration, login/logout and BCrypt password hashing
- Session authentication and validation
- Feed, profiles, search/discover
- Create/edit/soft-delete posts and media URLs
- Likes, multiple reactions, comments, bookmarks and reposts
- Hashtag discovery endpoint
- Follow/unfollow and private-account preference
- User blocking endpoint
- Stories with expiration
- Direct messages + unread counters
- Notifications + read state
- Post reporting foundation for moderation workflows
- Responsive calm UI with intentional color hierarchy
- PWA manifest + service worker
- Security response headers
- H2 development database and PostgreSQL Docker Compose
- Layered Controller / Service / Repository / Domain architecture

## Run
```bash
mvn clean spring-boot:run
```
Open `http://localhost:8080`.

For PostgreSQL:
```bash
docker compose up -d
mvn spring-boot:run
```

## Architecture
The backend keeps HTTP concerns in controllers, business rules in services, persistence in repositories, and persistence models in domain classes. This makes the application easier to test and extend.

## Production roadmap
For a real public deployment, the next hardening steps are external object storage (S3/MinIO), Redis, WebSocket/STOMP messaging, Flyway migrations, OAuth2/Passkeys, email verification and password reset, moderation/admin workflows, audit logs, rate limiting backed by Redis, observability, automated CI/CD, CDN, image/video processing, background jobs, backups and horizontal scaling.


## v3 additions
- WebSocket/STOMP endpoint at `/ws` and per-user realtime message topics.
- Spring Boot Actuator health/info endpoints.
- Lightweight API rate limiting (120 requests/minute/IP) for abuse resistance.
- Production-oriented Docker image and full app + PostgreSQL Compose stack.
- Environment-based PostgreSQL configuration for container deployment.

## v4 additions
- Private-account follow requests with accept/reject
- Mute users
- Account disable/deactivation endpoint
- Password change endpoint with current-password verification
- Paginated feed (`page`, `size`) with safe page size cap
- Trending feed based on recent engagement
- Disabled-account guard on authenticated requests
- Admin report listing endpoint for users with `role=ADMIN`
- Persistent user role and enabled flags

### New endpoints
- `DELETE /api/auth/account`
- `POST /api/auth/password`
- `GET /api/trending`
- `GET /api/follow-requests`
- `POST /api/follow-requests/{id}/accept`
- `POST /api/follow-requests/{id}/reject`
- `POST /api/users/{username}/mute`
- `GET /api/admin/reports`
"# feedline-by-ashkan" 
