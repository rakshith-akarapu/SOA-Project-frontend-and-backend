# PrecisionAuto Care — Vehicle Service & Fleet Management Platform

PrecisionAuto Care is a Spring Boot 4 / Spring Cloud microservices application with a React + Vite frontend, Eureka Service Discovery, Spring Cloud API Gateway, OpenFeign inter-service communication, JWT authentication with RBAC, Swagger/OpenAPI 3 documentation, Docker Compose orchestration, and AWS Terraform IaC.

## Architecture

```mermaid
flowchart LR
  Client["React Frontend / Postman"] -->|HTTP :8080| GW["API Gateway (:8080)"]
  GW -->|lb://AUTH-SERVICE| Auth["Auth Service (:8081)"]
  GW -->|lb://BOOKING-SERVICE| Booking["Booking Service (:8082)"]
  GW -->|lb://RECORD-SERVICE| Record["Record Service (:8083)"]
  GW -->|lb://BILLING-SERVICE| Billing["Billing Service (:8084)"]
  GW -->|lb://SERVICE-CENTER-SERVICE| Center["Service Center Service (:8085)"]
  Eureka["Eureka Server (:8761)"] -.->|Discovery| GW & Auth & Booking & Record & Billing & Center
  Booking -->|Feign + Bearer JWT| Center
  Booking -->|Feign + Bearer JWT| Record
  Record -->|Feign + Bearer JWT| Billing
  Auth --> AuthDB[(auth_db)]
  Booking --> BookingDB[(booking_db)]
  Record --> RecordDB[(record_db)]
  Billing --> BillingDB[(billing_db)]
  Center --> CenterDB[(service_center_db)]
```

## Microservices & Technology Stack

| Module | Port | Database | Responsibility |
| :--- | :---: | :--- | :--- |
| `common-security` | — | — | Shared `JwtService`, `JwtAuthenticationFilter`, `JwtPrincipal`, `UserRole`, `GlobalExceptionHandler`, `OpenApiConfig` |
| `eureka-server` | `8761` | — | Netflix Eureka service registry |
| `api-gateway` | `8080` | — | Spring Cloud Gateway WebFlux routing + global CORS |
| `auth-service` | `8081` | `auth_db` | User registration (`CUSTOMER`), login, `/api/auth/me`, BCrypt, JWT issuance |
| `booking-service` | `8082` | `booking_db` | Bookings, technician directory, pessimistic-locked technician assignment, status lifecycle |
| `record-service` | `8083` | `record_db` | Service records CRUD, service-type pricing lookup, triggers invoice creation |
| `billing-service` | `8084` | `billing_db` | Invoice generation, customer-scoped invoice queries, admin payment (`PAID`) |
| `service-center-service` | `8085` | `service_center_db` | Service center locations, active status, city lookup |

- **Backend:** Java 21, Spring Boot 4.0.8, Spring Cloud 2025.1.3, Spring Security, JJWT 0.12.6, OpenFeign, Spring Data JPA, PostgreSQL 16, Springdoc OpenAPI 3.0.0.
- **Frontend:** React 19, Vite 8, React Router 7.

---

## Core Workflows

### Authentication & Authorization Flow
1. `POST /api/auth/register` creates a `CUSTOMER` account with BCrypt-hashed password (`ADMIN` and `TECHNICIAN` accounts are bootstrapped via `ADMIN_USERNAME`/`ADMIN_PASSWORD` and `TECHNICIAN_USERNAME`/`TECHNICIAN_PASSWORD`).
2. `POST /api/auth/login` returns a signed HS384 JWT containing `sub` (username), `role`, and `userId` (1-hour expiry).
3. Every downstream service validates the JWT statelessly via `common-security`'s `JwtAuthenticationFilter` and enforces RBAC (`ADMIN`, `TECHNICIAN`, `CUSTOMER`) plus resource ownership.

### Booking → Record → Invoice Workflow
1. Customer (or staff) submits `POST /api/bookings` with `vehicleId`, `serviceCenterId`, `serviceType`, `serviceDate`.
2. `booking-service` verifies the center is active via `ServiceCenterClient` (`service-center-service`).
3. `booking-service` locks and assigns an available technician (`PESSIMISTIC_WRITE` + `@Version`), saves the booking (`CONFIRMED`), and calls `RecordServiceClient` (`record-service`).
4. `record-service` saves the service record, resolves the service price, and calls `BillingServiceClient` (`billing-service`) to create an `UNPAID` invoice linked to `userId` and `bookingId`.
5. The customer views their own invoices via `GET /api/billing`, `GET /api/billing/{id}`, or `GET /api/billing/booking/{bookingId}`.
6. Staff completes the booking (`PUT /api/bookings/{id}/status` → `COMPLETED`, freeing the technician), and Admin marks the invoice paid (`PUT /api/billing/{id}/pay`).

---

## Key API Endpoints (via `http://localhost:8080`)

- **Auth:** `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`
- **Service Centers:** `GET /api/service-centers`, `GET /api/service-centers/active`, `GET /api/service-centers/{id}`, `GET /api/service-centers/city/{city}`, `POST /api/service-centers` (Admin), `PUT /api/service-centers/{id}` (Admin), `DELETE /api/service-centers/{id}` (Admin)
- **Bookings & Technicians:** `POST /api/bookings`, `GET /api/bookings` (scoped for Customer), `GET /api/bookings/{id}`, `PUT /api/bookings/{id}/status` (Admin/Tech), `DELETE /api/bookings/{id}`, `GET /api/technicians`, `POST /api/technicians` (Admin/Tech), `PUT /api/technicians/{id}/availability` (Admin/Tech)
- **Service Records:** `GET /api/records`, `GET /api/records/{id}`, `POST /api/records`, `PUT /api/records/{id}` (Admin/Tech), `DELETE /api/records/{id}` (Admin)
- **Billing:** `GET /api/billing` (Admin: all; Customer: own), `GET /api/billing/{id}`, `GET /api/billing/booking/{bookingId}`, `PUT /api/billing/{id}/pay` (Admin), `DELETE /api/billing/{id}` (Admin)

---

## Running with Docker Compose

```bash
cp .env.example .env
# Edit .env with DB_USERNAME, DB_PASSWORD, JWT_SECRET (32+ chars), ADMIN_USERNAME, ADMIN_PASSWORD

docker compose up --build -d
docker compose ps
docker compose logs -f api-gateway
```

- **Stop (preserve DB volumes):** `docker compose down`
- **Stop and wipe DB volumes:** `docker compose down -v`
- **Rebuild single service:** `docker compose up -d --build --no-deps booking-service`

---

## Swagger UI (OpenAPI 3 + Bearer JWT)

Each REST microservice exposes Swagger UI on its port:
- Auth Service: `http://localhost:8081/swagger-ui.html`
- Booking Service: `http://localhost:8082/swagger-ui.html`
- Record Service: `http://localhost:8083/swagger-ui.html`
- Billing Service: `http://localhost:8084/swagger-ui.html`
- Service Center Service: `http://localhost:8085/swagger-ui.html`

Click **Authorize**, paste `<your-jwt-token>`, and use **Try it out** on any endpoint.

---

## Running Automated Tests

```bash
./SOA-BACKEND/auth-service/mvnw -f SOA-BACKEND/pom.xml test \
  -Dtest="*UnitTests,*MvcTest,*JpaTest,AuthSecurityTests,AuthServiceApplicationTests,EurekaServerApplicationTests,ApiGatewayApplicationTests" \
  -Dsurefire.failIfNoSpecifiedTests=false
```

Frontend lint & build:
```bash
cd precision-auto-frontend && npm run lint && npm run build
```

---

## Cloud Deployment

- **AWS + Terraform:** See [terraform/README.md](terraform/README.md) for VPC, restricted Security Groups, encrypted EBS, cost estimate, and `terraform apply` / `terraform destroy` instructions.
- **Railway (Quick Cloud Demo):** Deploy each service from `SOA-BACKEND/<service>/Dockerfile` (setting `SOA-BACKEND` as the root build context), attach 5 Railway PostgreSQL plugins, and set `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `EUREKA_URL` in Railway service variables.
