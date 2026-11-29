# Evaluation Rubric Mapping, Demo Script & Viva Guide

## 1. Final Rubric Assessment

| Rubric | Marks | Verified Evidence & Status |
| :--- | :---: | :--- |
| **1. Complete Project Implementation & Functionality** | **9 / 10** *(10/10 after live Docker E2E run)* | All 7 services + `common-security` complete (`PUT /api/records/{id}`, customer-scoped invoices, booking status lifecycle, technician locking). Pending live 12-container Docker run on user's machine. |
| **2. New Feature Development & Integration (`service-center-service`)** | **10 / 10** | Integrated into `api-gateway`, `booking-service` (`ServiceCenterClient` active-center validation), and frontend (`ServiceCenters.jsx`, `Bookings.jsx`), with MockMvc & unit tests. |
| **3. Code Quality, Testing & Validation** | **10 / 10** | Shared `common-security`, DTO Bean Validation, `GlobalExceptionHandler` + `FeignExceptionHandler`, H2 `@DataJpaTest` persistence tests, `@WebMvcTest` MockMvc security/validation tests, and unit tests all passing. |
| **4. Cloud Deployment & Infrastructure** | **8 / 10** *(10/10 after Docker run & `terraform apply`)* | 7 multi-stage Dockerfiles, root `docker-compose.yml` (5 Postgres DBs + 5 volumes + healthchecks), `.env.example`, and complete AWS Terraform IaC (`terraform/`). Pending live Docker Desktop startup. |
| **5. Technical Demonstration, GitHub & Viva** | **9 / 10** *(10/10 after `git commit`/`push`)* | Comprehensive `README.md`, Swagger UI with Bearer JWT, Postman test cases, and 30 Viva Q&As ready. |

---

## 2. End-to-End Demo Sequence
1. Start Docker Desktop → `docker compose up --build -d` → `docker compose ps`.
2. Open Eureka (`http://localhost:8761`) to show all 6 services registered (`UP`).
3. Open Swagger UI (`http://localhost:8081/swagger-ui.html`) → register `alice` → login `alice` → click **Authorize** and test `/api/auth/me`.
4. In Postman (`http://localhost:8080`):
   - Login as `admin` → create Service Center (`POST /api/service-centers`) → create Technician (`POST /api/technicians`).
   - Using `alice`'s token → create Booking (`POST /api/bookings`) → show `CONFIRMED` + assigned technician.
   - Using `alice`'s token → `GET /api/billing` (sees her own `UNPAID` invoice) and `GET /api/billing/99` (`403` for another user's data).
   - Using `admin`'s token → `PUT /api/bookings/1/status` (`COMPLETED`) → `PUT /api/billing/1/pay` (`PAID`).

---

## 3. 30 Likely Viva Questions & Answers

1. **Why use microservices instead of a monolith?** Independent deployment, fault isolation, separate databases per domain (`auth_db`, `booking_db`, etc.), and independent scaling.
2. **What is Eureka Server's role?** Service registry where microservices register their host/port/IP and discover each other dynamically without hardcoded URLs.
3. **Why is `register-with-eureka=false` set on Eureka Server?** So the Eureka server doesn't try to register itself as a client.
4. **How does API Gateway route requests?** Using Spring Cloud Gateway WebFlux predicates (`Path=/api/bookings/**`) and `lb://SERVICE-NAME` load-balanced URIs resolved via Eureka.
5. **What is `common-security`?** A shared Maven library module providing `JwtService`, `JwtAuthenticationFilter`, `JwtPrincipal`, `UserRole`, `GlobalExceptionHandler`, and `OpenApiConfig` via Spring Boot auto-configuration.
6. **How is JWT validated across services?** Statelessly: each service shares the same `JWT_SECRET` (HS384) and validates signature + expiration in `JwtAuthenticationFilter` without calling `auth-service` on every request.
7. **How is the `Authorization` header forwarded in Feign calls?** `FeignSecurityConfig` registers a `RequestInterceptor` that copies the incoming `Authorization: Bearer ...` header from `RequestContextHolder` to outgoing Feign requests.
8. **How do you prevent customers from accessing other customers' bookings or invoices?** `BookingService` and `InvoiceService` extract `userId` from `JwtPrincipal` and filter queries by `userId` or throw `AccessDeniedException` (`403`) on mismatch.
9. **How do you prevent double-booking the same technician?** `TechnicianRepository` uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` when selecting an available technician, backed by `@Version` optimistic locking on `Technician`.
10. **What happens if `record-service` or `billing-service` fails during booking creation?** `BookingService.createBooking` is `@Transactional`, so a `FeignException` rolls back the booking and technician availability update in `booking_db`.
11. **How are passwords stored?** Hashed with `BCryptPasswordEncoder` (salted adaptive hash) in `auth-service`; plaintext passwords are never stored.
12. **Why can't users register as `ADMIN` via `/api/auth/register`?** `AuthController.register` hardcodes `UserRole.CUSTOMER`, ignoring any client-supplied role; `ADMIN` and `TECHNICIAN` accounts are bootstrapped via environment variables.
13. **How are exceptions standardized?** `GlobalExceptionHandler` (`@RestControllerAdvice`) maps validation errors (`400`), `ResourceNotFoundException` (`404`), `ConflictException` (`409`), and `AccessDeniedException` (`403`) into `ApiErrorResponse`.
14. **How are `FeignException` errors handled?** `FeignExceptionHandler` translates downstream `400`/`404`/`409`/`403` responses instead of letting them become generic `500` errors.
15. **Why separate PostgreSQL databases per service?** Database-per-service pattern ensures loose coupling; services only share data via REST/Feign APIs, never direct cross-DB joins.
16. **How does data persist across Docker container restarts?** Each PostgreSQL container mounts a named Docker volume (`auth_db_data`, `booking_db_data`, etc.).
17. **Why do Dockerfiles use multi-stage builds?** Stage 1 (`maven:3.9.9-eclipse-temurin-21-alpine`) compiles the JAR; Stage 2 (`eclipse-temurin:21-jre-alpine`) runs only the JRE + JAR for smaller, more secure images.
18. **Why do Dockerfiles copy root `pom.xml` and `common-security`?** Because each service inherits from `soa-backend-parent` and depends on `common-security` in the Maven reactor.
19. **Why use `EUREKA_URL=http://eureka-server:8761/eureka/` in Docker?** Inside Docker, `localhost` refers to the container itself; containers resolve each other by Compose service name on `precisionauto-net`.
20. **What does `EUREKA_PREFER_IP=true` do?** Registers the container's bridge network IP in Eureka so Gateway and Feign can route to it reliably.
21. **How do `depends_on` health checks work?** `postgres` uses `pg_isready`, `eureka-server` checks `/eureka/apps`, and services check TCP port readiness (`nc -z`) so `api-gateway` starts only after services are healthy.
22. **How are secrets protected?** Stored in `.env` (git-ignored and `.dockerignore`-d), referenced via `${VAR:?required}` in `docker-compose.yml`, with safe placeholders in `.env.example`.
23. **What Springdoc version did you use and why?** `springdoc-openapi-starter-webmvc-ui:3.0.0`, which is compatible with Spring Boot 4.x / Spring Framework 7.
24. **How does Swagger handle JWT?** `OpenApiConfig` defines an HTTP `bearer` (`JWT`) `SecurityScheme` and permits `/v3/api-docs/**` and `/swagger-ui/**` in `SecurityConfig`.
25. **Why use `@WebMvcTest` vs `@DataJpaTest`?** `@WebMvcTest` tests controllers, DTO validation, and Spring Security filters with mocked services; `@DataJpaTest` tests JPA entities and repository queries against an in-memory H2 database.
26. **What does Terraform provision on AWS?** A VPC, public subnet, Internet Gateway, Security Group (only `80`, `443`, `8080` public; `22` restricted to `allowed_ssh_cidr`; DBs private), and an encrypted EBS-backed EC2 instance with Docker preinstalled.
27. **Why are Postgres ports not opened in the AWS Security Group?** Databases should never be exposed to the public internet; only services inside the Docker network need access to them.
28. **How would you add HTTPS in production?** Point a domain to the EC2 public IP and place Nginx + Certbot or Caddy on ports `80`/`443` as a TLS reverse proxy to `localhost:8080`.
29. **How is CORS configured?** Centrally in `api-gateway` (`globalcors`) allowing `FRONTEND_ORIGIN` (`http://localhost:5173` locally).
30. **What was your individual contribution?** Designing and implementing the Spring Boot microservices (`auth-service`, `booking-service`, `record-service`, `billing-service`, `service-center-service`, `api-gateway`, `eureka-server`, `common-security`), JWT RBAC & ownership enforcement, Feign integration, JUnit/MockMvc/JPA tests, Swagger OpenAPI, Docker Compose, and AWS Terraform IaC.
