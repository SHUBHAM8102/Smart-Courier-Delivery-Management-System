# Zipkin Distributed Tracing Guide

This project uses Spring Boot 3.3.5, Java 21, Maven, Spring Cloud Gateway, Eureka, and Spring MVC/WebFlux microservices.

Spring Cloud Sleuth was used with Spring Boot 2.x. For Spring Boot 3.x, the supported replacement is Micrometer Tracing with Brave and Zipkin. It gives the same result: trace IDs, span IDs, propagated headers, and traces visible in Zipkin.

## Folder Structure

```text
backend/
  pom.xml
  api-gateway/
    src/main/resources/application.yml
  auth-service/
    src/main/resources/application.yml
  delivery-service/
    src/main/java/.../config/RestTemplateConfig.java
    src/main/resources/application.yml
  tracking-service/
    src/main/resources/application.yml
  admin-service/
    src/main/java/.../config/WebClientConfig.java
    src/main/resources/application.yml
docker-compose.yml
```

## Maven Dependencies

The shared backend parent POM contains these dependencies, so every microservice inherits tracing support:

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-tracing-bridge-brave</artifactId>
</dependency>
<dependency>
    <groupId>io.zipkin.reporter2</groupId>
    <artifactId>zipkin-reporter-brave</artifactId>
</dependency>
```

Gradle equivalent:

```gradle
implementation "io.micrometer:micrometer-tracing-bridge-brave"
implementation "io.zipkin.reporter2:zipkin-reporter-brave"
```

## Application Configuration

Each service has this tracing configuration:

```yaml
management:
  tracing:
    sampling:
      probability: ${MANAGEMENT_TRACING_SAMPLING_PROBABILITY:1.0}
  zipkin:
    tracing:
      endpoint: ${ZIPKIN_ENDPOINT:http://localhost:9411/api/v2/spans}

logging:
  pattern:
    level: "%5p [${spring.application.name:},%X{traceId:-},%X{spanId:-}]"
```

The sampling value `1.0` sends every trace to Zipkin, which is best for local development. In production, use a lower value such as `0.1`.

## Run Zipkin Locally

Zipkin is included in `docker-compose.yml`.

```powershell
docker compose up -d zipkin
```

Zipkin UI:

```text
http://localhost:9411
```

To run the whole system:

```powershell
docker compose up --build
```

## Tracing REST Calls Between Services

Use Spring-created clients so Micrometer can inject tracing headers automatically.

Delivery service uses a traced, load-balanced `RestTemplate`:

```java
@Bean
@LoadBalanced
public RestTemplate restTemplate(RestTemplateBuilder restTemplateBuilder) {
    return restTemplateBuilder.build();
}
```

Admin service uses a traced, load-balanced `WebClient.Builder`:

```java
@Bean
@LoadBalanced
public WebClient.Builder webClientBuilder(ObservationRegistry observationRegistry) {
    return WebClient.builder().observationRegistry(observationRegistry);
}
```

Example real flow in this project:

```text
React frontend
  -> api-gateway
  -> delivery-service POST /api/deliveries
  -> admin-service GET /api/admin/internal/hubs/state/{state}
  -> delivery-service publishes RabbitMQ delivery.created event
  -> tracking-service consumes the event
```

The same trace ID should appear across the services involved in the request.

## Console Logs

After calling an API, logs should include values like this:

```text
INFO [delivery-service,6610afcf83f1c4d3a72e4c49098d17b2,a72e4c49098d17b2] Created delivery SC-12345678
INFO [admin-service,6610afcf83f1c4d3a72e4c49098d17b2,35c2d7a5d8a18e11] Hub availability checked
```

The first value is `spring.application.name`, the second is `traceId`, and the third is `spanId`.

## View Traces In Zipkin

1. Start Zipkin and the backend services.
2. Call an API through the gateway, for example login or create delivery.
3. Open `http://localhost:9411`.
4. Select a service such as `api-gateway`, `delivery-service`, or `admin-service`.
5. Click **Run Query**.
6. Open a trace to see the request timeline and each service span.

## Common Issues

- No traces in Zipkin: confirm Zipkin is running at `http://localhost:9411` and services use `ZIPKIN_ENDPOINT=http://zipkin:9411/api/v2/spans` inside Docker.
- Trace ID missing in logs: confirm the `logging.pattern.level` property exists in the service `application.yml`.
- REST calls do not share trace ID: create clients through `RestTemplateBuilder` or configure `WebClient.Builder` with `ObservationRegistry`; avoid plain `new RestTemplate()`.
- Only some requests appear: check `management.tracing.sampling.probability`; local development should use `1.0`.
- Docker service cannot reach Zipkin: inside Docker, use `http://zipkin:9411/api/v2/spans`, not `http://localhost:9411/api/v2/spans`.
