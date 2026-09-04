# Ashkan Social — Setup

## Local
1. Install JDK 21.
2. Install Maven 3.6.3+.
3. Run `mvn clean package`.
4. Run `mvn spring-boot:run`.
5. Browse to `http://localhost:8080`.

The default profile uses H2 and creates the schema automatically.

## PostgreSQL
Run:
```bash
docker compose up -d postgres
```
Then set:
```text
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ashkan
SPRING_DATASOURCE_USERNAME=ashkan
SPRING_DATASOURCE_PASSWORD=ashkan
```

For production, use environment variables/secrets rather than committing credentials.

## Notes
- Media is represented by URLs in this version; real file upload should use S3/MinIO/object storage.
- Sessions are suitable for a simple monolith; for horizontal scaling use Redis-backed sessions.
- Add Flyway before production schema evolution.
