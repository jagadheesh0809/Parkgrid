# ParkGrid Smart Urban Mobility

A Spring Boot / Java 25 microservices demo for parking availability, reservations, and billing.

## Run locally with Docker Compose

Prerequisites: Docker Desktop with Compose.

1. Copy `.env.example` to `.env`.
2. Replace the placeholder values. Use a unique database password, a random `PARKGRID_JWT_SECRET` of at least 32 bytes, and unique demo passwords of at least 12 characters.
3. Start the stack:

   ```bash
   docker compose up --build -d
   ```

4. Open [http://localhost:8080](http://localhost:8080).

Compose starts PostgreSQL, Eureka, and all application services. PostgreSQL data is stored in a named volume. The gateway and Eureka dashboard are published only on localhost. To stop the stack, run `docker compose down`; to also erase the local database, run `docker compose down -v`.

The demo driver and admin accounts are seeded only when their username and password are set in `.env`, and only when those usernames do not already exist. Existing account passwords are not changed when the environment values change.

## Deploy a free demo on Render

See [deploy/README.md](deploy/README.md) for Render setup. Render's free services sleep when idle, share monthly runtime hours, and its free PostgreSQL database expires after 30 days; this is for demos only.

## Local Java development

Prerequisites: Java 25, Maven 3.9+, and a PostgreSQL database.

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `PARKGRID_JWT_SECRET` in the environment before launching services. Use the same JWT secret for auth, parking, and booking.

```bash
mvn clean package
mvn -pl eureka-server spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl parking-service spring-boot:run
mvn -pl booking-service spring-boot:run
mvn -pl billing-service spring-boot:run
```

## Demo limitations

This project is intended for learning and portfolio demonstrations, not production use. Before using it with real users or sensitive data, replace the demo password hashing with a password-specific hashing algorithm, review authentication and authorization, and use managed backups and database isolation.
