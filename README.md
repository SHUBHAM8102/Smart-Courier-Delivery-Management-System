# SmartCourier Delivery Management System

SmartCourier is a full-stack courier delivery platform built with a React frontend and Spring Boot microservices backend. The system includes JWT authentication, API gateway routing, service discovery with Eureka, asynchronous events with RabbitMQ, PostgreSQL persistence, Swagger docs, Docker setup, SonarQube configuration, and seed data for local testing.

## Monorepo Layout

- `backend/` Spring Boot microservices and shared Maven parent
- `frontend/` React + Vite application
- `docs/` architecture and quick notes
- `postman/` sample Postman collection

## Services

- `eureka-server`
- `api-gateway`
- `auth-service`
- `delivery-service`
- `tracking-service`
- `admin-service`

## Folder Structure

- `backend/` Maven parent plus all Spring Boot services
- `frontend/` React + Vite + Tailwind client
- `docker/` database bootstrap assets
- `docs/architecture.md` quick architecture summary
- `postman/SmartCourier.postman_collection.json` API collection

## Local Run

### Backend

1. Start PostgreSQL and RabbitMQ locally, or use Docker Compose.
2. Build and test backend:

```powershell
cd backend
mvn clean test
```

To test one service only:

```powershell
cd backend
mvn -pl delivery-service -am test
```

Do not add `sonar:sonar` when you only want to test services. SonarQube scanning requires a Sonar token.

3. Run services in this order if you are starting manually:

```powershell
mvn -pl eureka-server spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl delivery-service spring-boot:run
mvn -pl tracking-service spring-boot:run
mvn -pl admin-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

Default frontend dev URL: `http://localhost:5173`

## Docker Compose

Run the full platform with:

```powershell
docker compose up --build
```

Important URLs:

- Frontend: `http://localhost:5173`
- Gateway: `http://localhost:8080`
- Eureka: `http://localhost:8761`
- PostgreSQL Docker: `localhost:5433`
- pgAdmin: `http://localhost:5050`
- RabbitMQ UI: `http://localhost:15672`
- Zipkin UI: `http://localhost:9411`
- SonarQube: `http://localhost:9000`

## Default Credentials

- Admin user: `admin@smartcourier.com` / `Admin@123`
- Customer user: `customer@smartcourier.com` / `Customer@123`
- pgAdmin: `admin@smartcourier.com` / `admin123`

## Swagger URLs

- Auth: `http://localhost:8081/swagger-ui.html`
- Delivery: `http://localhost:8082/swagger-ui.html`
- Tracking: `http://localhost:8083/swagger-ui.html`
- Admin: `http://localhost:8084/swagger-ui.html`
- Gateway: `http://localhost:8080/swagger-ui.html`

## SonarQube

1. Start SonarQube with Docker Compose or your own server.
2. Open `http://localhost:9000`, login, then create a token from **My Account -> Security -> Generate Tokens**.
3. Build the backend classes first:

```powershell
cd backend
mvn clean test
```

4. Run the backend scan with your token:

```powershell
cd backend
$env:SONAR_TOKEN="paste_your_token_here"
mvn verify sonar:sonar -Dsonar.token=$env:SONAR_TOKEN
```

To scan only `delivery-service`:

```powershell
cd backend
$env:SONAR_TOKEN="paste_your_token_here"
mvn -pl delivery-service -am verify sonar:sonar -Dsonar.token=$env:SONAR_TOKEN
```

Common scan issues:

- `Not authorized`: create a Sonar token and pass it with `-Dsonar.token=$env:SONAR_TOKEN`.
- If SonarQube reports missing binaries, run `mvn clean test` first so `target/classes` exists.
- The `Plugin is modifying testCompileSourceRoots` message is a Maven 4 compatibility warning, not a test failure.

## Common Errors and Fixes

- `401 Unauthorized` from the gateway:
  Use `/gateway/auth/login` first and send `Authorization: Bearer <token>` on protected endpoints.
- `Tracking record not found` after creating a delivery:
  Wait a moment for RabbitMQ delivery-created consumption, then retry.
- `Frontend cannot reach backend`:
  Check `VITE_API_BASE_URL` and confirm the gateway is running on port `8080`.
- `Services do not appear in Eureka`:
  Ensure `eureka-server` is up before starting the other services.
- `Database connection refused`:
  Confirm PostgreSQL is reachable, the four SmartCourier databases were created, and the local credentials match `postgres / root`.

## Verification Completed

- Backend: `mvn clean test`
- Frontend: `npm run build`
