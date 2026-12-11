---
name: project-conventions
description: Use this skill whenever working in this repository — adding or changing a feature, writing or changing tests, touching pom.xml/application.properties, or editing project docs. It is the single source of truth for this repo's stack, architecture, testing, and style conventions.
version: 1.0.0
---

# Project Conventions

## Stack

- Quarkus + Maven + JDK 17. **Not Spring Boot.** A Spring Boot migration was evaluated and reverted on 2026-12-11 — don't propose or start one again unless explicitly asked.
- Build/run via `./mvnw`. The `%test.` datasource is H2 (`src/main/resources/application.properties`) so `@QuarkusTest`/`@QuarkusIntegrationTest` run without Docker/Dev Services. Keep it that way unless asked to switch to a real Postgres for tests.

## Architecture — don't unify what's deliberately different

- `warehouses` follows hexagonal layering: `domain/{models,ports,usecases}` must stay framework-agnostic — zero `io.quarkus.*` / `jakarta.persistence.*` imports in that subtree. `adapters/{database,restapi}` is where Quarkus/JPA/JAX-RS specifics live.
- `products` and `stores` use a simpler Panache Active-Record/Repository CRUD style directly in the REST resource.
- This split is intentional. Don't refactor one style into the other for "consistency" unless explicitly asked.

## Legacy / external integration — commit before call

- Any call to an external or legacy system (e.g. `LegacyStoreManagerGateway`) must happen strictly **after** the owning DB transaction has committed, never from inside it.
- Established pattern: the persistence step lives in its own `@Transactional` service method (e.g. `StoreService`); the REST resource method that calls it is *not* itself `@Transactional`. By the time the resource calls the gateway, the service call has already returned, so the transaction has already committed.
- Apply the same split to any new mutating endpoint that talks to an external system.

## Testing

- Every new or changed production method needs positive, negative, and error-path tests — not just the happy path.
- Mock collaborators with `@InjectMock` (quarkus-junit5-mockito); assert REST behavior with RestAssured (existing convention in this repo).
- JaCoCo is wired in `pom.xml` (`prepare-agent`+`report` on `test`, `check` on `verify`, 80% line minimum). `haltOnFailure` is `false` for now — only flip it to `true` once coverage is genuinely near 80% across the codebase.
- Prefer tests that prove the actual guarantee (e.g. "the row still exists after the downstream call fails") over call-order verification alone — the latter can pass even on a subtly broken implementation.

## Code style

- No comments that restate what the code does. Only comment a non-obvious WHY (a hidden constraint, a workaround, a guarantee that isn't visible from reading the code).
- Apply SOLID where it earns its complexity (e.g. SRP: separate HTTP/orchestration from transaction boundaries from external integration) — don't force a pattern for its own sake.
- Prefer the Stream API for collection transforms/filters when it reads at least as clearly as a loop; don't force it where a loop with early returns is clearer.
- Logging via `org.jboss.logging.Logger`; never `System.out` or `printStackTrace()`.
- No unrequested refactors or scope creep bundled into a change's diff — surface the idea instead of silently doing it.

## Domain & business rules

This is a warehouse colocation management system: `Location` (a city/area), `Store` (sells products), `Warehouse` (holds stock for distribution to stores), `Product` (the goods).

- Warehouse creation validates, in order: business unit code not already in use → location identifier resolves to an existing `Location` → location hasn't reached `maxNumberOfWarehouses` → requested capacity fits the location's remaining `maxCapacity` → requested stock does not exceed the requested capacity.
- Warehouse replace (`POST /warehouse/{businessUnitCode}/replacement`) additionally requires: the new warehouse's capacity can accommodate the old warehouse's stock, and the new warehouse's stock matches the old warehouse's stock exactly. On success: archive the old warehouse (`archivedAt` set) and create the new one reusing the same `businessUnitCode`.
- Warehouse-to-product-to-store fulfillment association: max 2 warehouses per product per store, max 3 warehouses per store, max 5 product types per warehouse.

## Process

- Work feature by feature — Location, Store, Warehouse, then the fulfillment association — explaining each step before moving to the next.
- Never push to GitHub, create commits, or run destructive git operations without explicit per-action confirmation.
