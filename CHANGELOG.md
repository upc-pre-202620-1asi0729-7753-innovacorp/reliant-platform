# Changelog

All notable changes to the Reliant Platform are documented in this file. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project adheres to [Semantic Versioning](https://semver.org/).

## [2.0.0] - 2026-11-28
### Added
- Billing bounded context: plan catalog seeded on startup (Operator for recuperation suppliers, Asset Owner for mining companies), subscriptions with at most one active per organization, a 30-day trial started when an organization registers, and `GET /api/v1/plans`, `GET /api/v1/plans/{id}`, `GET/POST /api/v1/subscriptions`, `GET /api/v1/subscriptions/{id}`.
- Integration events as the published language between bounded contexts: `OrganizationRegisteredIntegrationEvent` (iam) and `SpraySessionStartedIntegrationEvent` (process monitoring), translated from internal domain events by application-layer handlers.
- Fault Diagnosis seeds the FESA default rules when a supplier organization registers, and `POST /api/v1/fault-rules/defaults` restores any missing default rule on demand.
- Traceability links spray sessions to recuperations by reacting to the session started event, and links customers to the asset-owner organization that signs up with their RUC.
- `IamContextFacade` (anti-corruption layer of iam) to resolve an asset-owner organization by RUC and an organization legal name by id.
- Localized validation messages: domain guards throw message-bundle keys resolved per `Accept-Language` (English and Spanish) into RFC 9457 problem details.
- Multi-stage `Dockerfile` and docker compose files for a local deployment (containerized MySQL, host MySQL) and for verifying the production image.
- Unit tests for the result type, problem-detail localization, integration event handlers, aggregates, the iam facade and the billing rules.

### Changed
- `TraceabilityContextFacade` is query-only; the session link is no longer written through the ACL.
- `GET /api/v1/fault-rules` and fault case opening no longer seed rules as a side effect.
- Aggregate roots expose no setters; persistence rebuilds them through `reconstitute` factories.
- The `dev` profile is tracked and reads the same environment variables as `prod`, with local defaults.
- The production profile trusts the reverse proxy's forwarded headers (Azure App Service).

### Fixed
- `Recipe` reconstitution no longer re-registers the creation event on every save.
- Rejected bearer tokens are no longer logged at info level.



## [1.0.0] - 2026-11-13
### Added
- IAM bounded context: organization sign-up with administrator, JWT sign-in, roles catalog, user listing and role assignment.
- Equipment bounded context: HVOF systems with subsystems and controllers, process recipes with nominal, warning and shutdown bands and the DRAFT → ACTIVE → RETIRED publication cycle.
- Traceability bounded context: customers, recovered components and recuperation orders linked to spray sessions.
- Process Monitoring bounded context: spray sessions with recipe bands frozen at start, reading ingestion classified by band, deviation counts, passes, completion and abortion.
- Fault Diagnosis bounded context: cause-effect rules (FESA defaults seeded per organization) and fault cases opened automatically from out-of-band readings, with acknowledgement and resolution.
- Reporting bounded context: customizable report templates (quality certificate and session report seeded per organization) and the registry of generated reports.
- Shared kernel: `Result`/`ApplicationError`, localized RFC 9457 problem details (EN/ES), domain event publication, CORS, OpenAPI with bearer authentication.
- Production profile for Azure App Service and MySQL Flexible Server with the schema created on startup.
