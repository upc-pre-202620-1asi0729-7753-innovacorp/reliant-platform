# Reliant Platform

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE.md)

## Overview

A Spring Boot REST API, built with Domain-Driven Design and CQRS, that backs the **Reliant** web application: monitoring and traceability of HVOF (High Velocity Oxygen Fuel) thermal-spray recuperation processes. It records HVOF systems and their process recipes, traces recovered components and recuperation orders, ingests process readings from the spray booth and classifies them against the recipe bands, opens fault cases from out-of-band readings, and issues quality certificates and configurable reports.

The project is organized around bounded contexts plus a `shared` kernel, using application-layer command/query contracts, a `Result` type for command outcomes, and JPA persistence on MySQL.

| Bounded context | Package | Responsibility |
|---|---|---|
| Equipment | `equipment` | HVOF systems, subsystems, controllers, process recipes, edge devices |
| IAM | `iam` | Organizations, users, roles, JWT authentication |
| Traceability | `traceability` | Customers, recovered components, recuperation orders |
| Process Monitoring | `processmonitoring` | Spray sessions, passes, readings and band classification |
| Fault Diagnosis | `faultdiagnosis` | Cause-effect rules and fault cases |
| Billing | `billing` | Plan catalog and organization subscriptions |
| Notifications | `notifications` | Alerts raised from integration events, escalation, Mailchimp e-mail and newsletter |
| Reporting | `reporting` | Report templates, template sharing, quality certificates |
| Shared | `shared` | Auditable base classes, `Result`, error handling, OpenAPI, CORS |

> Contexts are added incrementally; see the Features section for what is available in the current release.

## Features
All endpoints live under `/api/v1` and, except sign-up and sign-in, require a `Bearer` JWT. The authenticated user's organization is the tenant boundary.

| Bounded context | Endpoints |
|---|---|
| IAM | `POST /users` (sign-up: organization + administrator), `POST /tokens` (sign-in), `GET /users`, `GET /users/me`, `GET /users/{id}`, `PUT /users/{id}/roles`, `GET /roles`, `GET/PUT /users/me/preferences` |
| Equipment | `POST/GET /hvof-systems`, `GET /hvof-systems/{id}`, `PATCH /hvof-systems/{id}/status`, `POST/GET /hvof-systems/{id}/subsystems`, `POST/GET /hvof-systems/{id}/controllers`, `POST /hvof-systems/{id}/controllers/{controllerId}/tags/import`, `GET .../tags`, `PATCH .../tags/{tagId}/mapping`, `POST/GET /recipes`, `GET /recipes/{id}`, `PATCH /recipes/{id}/publication`, `PUT /recipes/{id}/derived-parameters` |
| Traceability | `POST/GET/PUT /customers`, `POST/GET /components` (`?customerId=` optional; asset owners see every supplier), `GET /components/{id}/history`, `POST/GET /components/{id}/field-returns`, `GET /field-returns/{id}`, `GET /pcr-compliance?groupBy=`, `POST/GET /recuperations`, `PATCH /recuperations/{id}/completion` |
| Process Monitoring | `POST/GET /spray-sessions`, `PATCH /spray-sessions/{id}/completion`, `PATCH /spray-sessions/{id}/abortion`, `PATCH /spray-sessions/{id}/assignment`, `POST/GET /spray-sessions/{id}/readings`, `GET /spray-sessions/{id}/deviations`, `POST /spray-sessions/{id}/passes`, `POST /hvof-systems/{id}/readings?timeZone=` (telemetry ingress), `GET /hvof-systems/{id}/spray-sessions?from=&to=` |
| Fault Diagnosis | `GET /fault-rules`, `POST /fault-rules/defaults` (restores the FESA defaults), `POST/PUT /fault-rules`, `GET /fault-cases?spraySessionId=&status=`, `GET /fault-cases/frequency?from=&to=`, `GET /fault-cases/recurring-patterns`, `PATCH /fault-cases/{id}/acknowledgement`, `PATCH /fault-cases/{id}/resolution` |
| Reporting | `GET /report-templates` (seeds the standard templates), `POST/PUT /report-templates`, `PATCH /report-templates/{id}/status`, `PATCH /report-templates/{id}/sharing`, `POST/GET /generated-reports` (`?componentId=` for asset owners) || Billing | `GET /plans`, `GET /plans/{id}`, `POST/GET /subscriptions`, `GET /subscriptions/{id}` |
| Billing | `GET /plans`, `GET /plans/{id}`, `POST/GET /subscriptions`, `GET /subscriptions/{id}` |
| Notifications | `GET /alerts?status=&severity=`, `GET /alerts/{id}`, `PATCH /alerts/{id}/attention`, `POST /newsletter/subscriptions` (anonymous) |

Out-of-band readings raise a domain event that opens a fault case with the probable cause and recommended action of the matching rule. Contexts integrate through integration events (`<context>.interfaces.events`) and query-only ACL facades (`<context>.interfaces.acl`); see ADR-0012. Interactive API docs: Swagger UI at `/swagger-ui.html`.

## Technologies
- Java 21 (compiles with JDK 21 or newer) and Spring Boot 4
- Apache Maven (or the bundled `./mvnw` wrapper)
- Spring Web (REST controllers)
- Spring Data JPA (Hibernate) with MySQL
- Spring Validation (Jakarta Bean Validation)
- Spring Security with JWT (jjwt)
- SpringDoc OpenAPI 3 / Swagger UI
- Lombok (compile-time helpers)
- PlantUML (architecture diagrams in `docs/`)

## Prerequisites
- JDK 21 or higher
- Maven (or the bundled `./mvnw` wrapper)
- MySQL 8.4+ running locally

## Environment variables
Both profiles read the same variables; `dev` defaults every one of them so a fresh clone runs against a local MySQL with nothing to set:

| Variable | `dev` default | Description |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` (via `spring.profiles.default`) | Active Spring profile |
| `DATABASE_URL` | `localhost` | MySQL host |
| `DATABASE_PORT` | `3306` | MySQL port |
| `DATABASE_NAME` | `reliant-os` | Database (created on first start in `dev`) |
| `DATABASE_USER` | `reliant` | MySQL username |
| `DATABASE_PASSWORD` | `reliant` | MySQL password |
| `PORT` | `8080` | HTTP port |
| `JWT_SECRET` | *(from `application.properties`)* | HMAC-SHA256 signing key, 32+ characters; required in `prod` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Comma-separated origins of the web application; required in `prod` |
| `MAILCHIMP_TRANSACTIONAL_API_KEY` | *(empty)* | Mailchimp Transactional (Mandrill) key used to e-mail alerts; when empty the alerts are only kept in the platform |
| `MAILCHIMP_FROM_EMAIL` / `MAILCHIMP_FROM_NAME` | `alerts@reliant.innovacorp.pe` / `Reliant` | Sender of the alert e-mails |
| `MAILCHIMP_API_KEY` / `MAILCHIMP_SERVER_PREFIX` / `MAILCHIMP_AUDIENCE_ID` | *(empty)* | Marketing API key (`xxxx-us21`), its data center (`us21`) and the audience that receives the newsletter subscriptions |
| `ALERT_ESCALATION_MINUTES` | `30` | Minutes a CRITICAL alert may stay unattended before it is escalated to the administrators |
| `ALERT_ESCALATION_CHECK_MILLIS` | `300000` | Period of the escalation job |
| `FAULT_RECURRENCE_THRESHOLD` / `FAULT_RECURRENCE_PERIOD_DAYS` | `3` / `30` | Occurrences and window that mark a fault pattern as recurring |

Production (`SPRING_PROFILES_ACTIVE=prod`) requires every variable from the environment (see `application-prod.properties`). The schema is created on startup. Deployment on Azure App Service is described in [`docs/azure-deployment.md`](docs/azure-deployment.md).

## Spring profiles

| Profile | Usage |
|---|---|
| `dev` *(default)* | Local MySQL with SSL disabled; SQL logging on; creates the `reliant-os` database if missing |
| `prod` | Every variable required from the environment; SSL required; SQL logging off; trusts the reverse proxy's `X-Forwarded-*` headers (Azure App Service) |

## Running with Docker
The multi-stage [`Dockerfile`](Dockerfile) builds the jar with the Maven wrapper and runs it on a JRE image. Two compose files cover the local deployment:

| Compose file | What it does |
|---|---|
| `docker-compose.container-db.yml` | Starts MySQL 8.4 in a container (host port `3307`) and the API on `8080` with `SPRING_PROFILES_ACTIVE=dev` |
| `docker-compose.host-docker-internal.yml` | Only the API, pointing at the MySQL already installed on your computer (`host.docker.internal`) |
| `docker-compose.prod.yml` | Builds the production image (`reliant-platform:2.1.1`) and runs it with every variable taken from your environment, to verify the exact image against the Azure database before a deploy |

```bash
docker compose -f docker-compose.container-db.yml up --build
# ... Swagger UI at http://localhost:8080/swagger-ui/index.html
docker compose -f docker-compose.container-db.yml down -v
```

## Telemetry simulator
`tools/telemetry-simulator/simulate.py` replays a spray session against `POST /api/v1/hvof-systems/{id}/readings` (nominal readings, a warning and a shutdown excursion, recipe number and `SPRAY_ACTIVE` edges). See `tools/telemetry-simulator/README.md`.

## Architecture notes
- `<context>.application.commandservices` and `<context>.application.queryservices` define the application-layer service contracts
- `<context>.application.internal.commandservices` and `<context>.application.internal.queryservices` contain the implementations
- `shared.application.result.Result` models command outcomes without introducing HTTP or domain concepts
- Each context exposes a sealed `*CommandFailure` that the REST layer maps to localized `ProblemDetail` responses (English and Spanish)
- `<context>.interfaces.acl` exposes a context facade; other contexts call it only through an `outboundservices.acl.External*Service`
- The authenticated user's organization (from the JWT) is the tenant boundary for every query and command

## Error responses
- Validation and domain input errors return `400 Bad Request` with a `ProblemDetail` payload.
- Duplicate registrations (for example, an HVOF system code already used by the organization) return `409 Conflict` with a localized `ProblemDetail` payload.
- Not-found lookups return `404 Not Found` with a localized `ProblemDetail` payload.
- Requests outside the caller's organization return `403 Forbidden`.

## Getting Started
1. Clone the repository:
   ```bash
   git clone https://github.com/upc-pre-202620-1asi0729-7753-innovacorp/reliant-platform.git
   cd reliant-platform
   ```
2. Have MySQL running locally with a `reliant`/`reliant` user (or export `DATABASE_USER`/`DATABASE_PASSWORD` for yours).
3. Build the project:
   ```bash
   ./mvnw clean install
   ```
4. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Access the API:
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - Or send requests directly, for example:
     ```bash
     curl -X POST http://localhost:8080/api/v1/hvof-systems \
          -H "Content-Type: application/json" \
          -d '{"organizationId": 1, "code": "HVOF-01", "serialNumber": "JP5000-2019-0421", "systemManufacturer": "Praxair", "systemModel": "JP-5000", "fuelType": "KEROSENE"}'
     ```

## Web application
The Angular client that consumes this API lives in [`reliant-webapp`](https://github.com/upc-pre-202620-1asi0729-7753-innovacorp/reliant-webapp).

## License
MIT, see [`LICENSE.md`](LICENSE.md).

---
Developed by **InnovaCorp** · UPC · 1ASI0729 Open Source Applications Development.
