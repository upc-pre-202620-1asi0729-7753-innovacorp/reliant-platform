# Changelog

All notable changes to the Reliant Platform are documented in this file. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project adheres to [Semantic Versioning](https://semver.org/).

## [2.1.1] - 2026-11-29
### Fixed
- Compilation of the 2.1.0 release: `FaultCase` recurrence fields, the `AudienceResult` factory that clashed with its record accessor, and the `CustomerRepository` dependency of `RecoveredComponentQueryServiceImpl`.

## [2.1.0] - 2026-11-29
### Added
- Notifications bounded context: `Alert` aggregate raised from integration events (parameter deviations, critical fault cases, recurring patterns, recipe mismatches, unassigned sessions, premature failures), `GET /api/v1/alerts?status=&severity=`, `GET /api/v1/alerts/{id}`, `PATCH /api/v1/alerts/{id}/attention`, deduplication of pending alerts, scheduled escalation of unattended CRITICAL alerts and e-mail delivery through Mailchimp Transactional with the alert kept in the platform when the e-mail fails.
- Newsletter subscriptions from the landing page (`POST /api/v1/newsletter/subscriptions`, anonymous) synchronized with a Mailchimp audience.
- User preferences (`GET/PUT /api/v1/users/me/preferences`): temperature, pressure and flow units, in-app and e-mail alert channels and the minimum severity that triggers an e-mail; `IamContextFacade.fetchEmailAlertRecipients` resolves the recipients per organization and severity.
- Controller tag catalog: `POST /api/v1/hvof-systems/{id}/controllers/{controllerId}/tags/import` imports the tags exported from the controller, normalizes their data types and proposes a role per tag; `GET .../tags` lists them and `PATCH .../tags/{tagId}/mapping` confirms the mapping to a subsystem, process parameter and unit (two tags cannot feed the same parameter).
- Derived parameters per recipe (`PUT /api/v1/recipes/{id}/derived-parameters`) computed by the platform from two measured parameters on every ingestion batch, and `applicableComponentTypes` on recipes.
- HVOF system status (`PATCH /api/v1/hvof-systems/{id}/status`, ACTIVE / MAINTENANCE / INACTIVE); telemetry is rejected while the system is not ACTIVE.
- Telemetry ingress per system (`POST /api/v1/hvof-systems/{id}/readings?timeZone=`): readings reach the active session of the system; when none exists an UNASSIGNED session is opened and raised as an alert, and `PATCH /api/v1/spray-sessions/{id}/assignment` assigns it to a recuperation and recipe afterwards. The batch also verifies the recipe number loaded in the controller against the session recipe and tracks the `SPRAY_ACTIVE` flag to open and close passes automatically.
- Session history per system (`GET /api/v1/hvof-systems/{id}/spray-sessions?from=&to=`) and the `tools/telemetry-simulator` script that replays a spray session against the API.
- Field returns and PCR compliance: `POST /api/v1/components/{id}/field-returns`, `GET /api/v1/field-returns/{id}`, `GET /api/v1/components/{id}/field-returns`, `GET /api/v1/components/{id}/history` and `GET /api/v1/pcr-compliance?groupBy=SUPPLIER|MACHINE_MODEL|COMPONENT_TYPE&from=&to=`; a return below the PCR target raises `PrematureFailureDetectedEvent` linked to the originating spray sessions.
- Consolidated component view for asset owners: `GET /api/v1/components` (every supplier that served the organization, with `supplierLegalName` and `lastDeliveredAt`) and `GET /api/v1/generated-reports?componentId=` for the certificates of a component.
- Fault frequency report (`GET /api/v1/fault-cases/frequency?from=&to=`) and recurring patterns (`GET /api/v1/fault-cases/recurring-patterns`): the case that reaches `faultdiagnosis.recurrence.threshold` occurrences within `faultdiagnosis.recurrence.period-days` is marked recurring and raises `RecurringFaultPatternDetectedEvent`.
- Report template sharing (`PATCH /api/v1/report-templates/{id}/sharing`, PRIVATE / ORGANIZATION / SHARED with specific users); only usable templates generate reports.
- `ApplicationError.serviceUnavailable` → `503 Service Unavailable` problem details for failing external services.
- Unit tests for every new aggregate and for the alert command service.

### Changed
- `SpraySession` accepts readings in the ACTIVE and UNASSIGNED states, freezes the bands on assignment and exposes `recipeVerification`, `recipeApplicabilityWarning` and `currentPassStartedAt`.
- `GET /api/v1/components` accepts `customerId` as an optional filter instead of a required parameter.
- `FaultCaseOpenedEvent` carries the parameter, band, cause, action and recurrence data consumed by Notifications.
- Spanish and English message bundles extended with every new validation key and error message.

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
