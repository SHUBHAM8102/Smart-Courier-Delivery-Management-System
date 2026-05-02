# Architecture Notes

## Flow

`React frontend -> API Gateway -> Spring Boot microservices -> PostgreSQL`

## Service Responsibilities

- `auth-service`: signup, login, JWT, user seed data
- `delivery-service`: delivery booking and lifecycle
- `tracking-service`: tracking timeline, document upload, proof of delivery
- `admin-service`: dashboard, reports, deliveries, users, hubs
- `api-gateway`: route entry point and JWT validation
- `eureka-server`: service registration and discovery

## Messaging

- `delivery-service` publishes `delivery.created`
- `tracking-service` consumes `delivery.created` and publishes `tracking.updated`
- `admin-service` consumes `tracking.updated` and logs notification-style output
