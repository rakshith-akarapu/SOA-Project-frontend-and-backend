# PrecisionAuto Care frontend

React + Vite frontend for the PrecisionAuto Care Spring Boot services.

## Run the frontend

```sh
cp .env.example .env
npm install
npm run dev
```

During development, Vite proxies `/api` to the local gateway at `http://localhost:8080`; leave `VITE_API_BASE_URL` unset. Set `VITE_API_BASE_URL` in `.env` only when the gateway is hosted elsewhere. Do not put credentials or JWT secrets in frontend environment variables.

## Backend connection

Sign in with a backend account. The Auth Service accepts a username and password and returns a signed JWT as a plain-text response. The browser holds that token in `sessionStorage` and sends it as a Bearer token to the API Gateway.

Live frontend pages call:

| Frontend feature | Gateway endpoint | Backend support |
| --- | --- | --- |
| Sign in | `POST /api/auth/login` | Username/password; returns JWT text |
| Register | `POST /api/auth/register` | Creates a customer account; role is assigned as `CUSTOMER` by the backend |
| Bookings | `GET`, `POST`, `DELETE /api/bookings` | Create expects numeric user/vehicle IDs and an active service-center ID; user and vehicle lookup APIs are absent |
| Service centers | `GET`, `POST`, `PUT /api/service-centers` | No technician-count field in the backend model |
| Technicians | `GET`, `POST`, `PUT /api/technicians/{id}/availability` | Availability is a boolean; technician model has no experience or leave status |
| Service records | `GET /api/records` | Records are created by booking workflow; backend has no status or price fields |
| Invoices | `GET /api/billing` | Invoices are created by record workflow; payment status has no update endpoint |

Bookings currently require numeric IDs because the backend has no customer/vehicle lookup APIs; the booking page does not invent names, registrations, or appointment times. The backend creates a record and invoice as part of the booking flow. Reports and dashboard figures remain labeled sample data; Settings are session-only because those APIs do not exist yet.

## Start the backend

Start PostgreSQL with the databases and credentials configured in each service's `src/main/resources/application.properties`, then start the services in this order:

1. `eureka-server` (port 8761)
2. `auth-service` (8081), `booking-service` (8082), `record-service` (8083), `billing-service` (8084), and `service-center-service` (8085)
3. `api-gateway` (8080)

Run each service from its module directory with `bash ./mvnw spring-boot:run` (the wrapper may not be directly executable in some macOS environments). Set `JWT_SECRET` in the environment to the same secret for all services; it must be at least 32 bytes. Set `FRONTEND_ORIGIN` if the Vite frontend is not hosted at `http://localhost:5173`.

## Roles and first administrator

Public registration creates a `CUSTOMER` account. Customers can use the dashboard and view service centers; operational screens are reserved for staff. `TECHNICIAN` accounts can manage bookings, technicians, and service records. `ADMIN` accounts can also manage service centers and view invoices.

To create the initial administrator, configure these environment variables for **Auth Service only**, then restart Auth Service once:

```sh
export ADMIN_USERNAME=admin
export ADMIN_PASSWORD='choose-a-strong-password'
export TECHNICIAN_USERNAME=technician
export TECHNICIAN_PASSWORD='choose-a-strong-password'
```

Each account is created only when its username and password are both configured. The bootstrap creates it if absent, or promotes an existing account with that username to the configured role; it never stores a password in the repository. Remove the variables after the accounts exist.

## Checks

```sh
npm run lint
npm run build
```
