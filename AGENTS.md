# AGENTS.md — CRM Activity Feed

## Architecture

Fully **reactive** Spring Boot 3.2 / Java 17 service exposing a paginated client activity feed over WebFlux. The data flow is:

```
Controller (WebFlux) → ActivityFeedService
  → Redis (cache-aside, reactive) → Postgres (R2DBC) wrapped in Resilience4j circuit breaker
```

- **Single read-only endpoint**: `GET /api/v1/clients/{clientId}/activities?type=&page=&size=`
- **Cache-aside pattern**: Redis is checked first; on miss, Postgres is queried through a circuit breaker, then the result is cached with a configurable TTL (`app.cache.activity-feed-ttl`, default `PT2M`).
- **Circuit breaker** (`activityFeedDb`) protects the DB path — when open, `GlobalExceptionHandler` converts `CallNotPermittedException` into a `503 ProblemDetail` JSON response.

## Package Layout

```
com.example.crm.activity
├── api/              # REST controller + GlobalExceptionHandler + DTOs (api/dto/)
├── config/           # RedisConfig, ResilienceConfig, ReactiveHttpConfig
├── domain/           # R2DBC entities (ClientActivity) + enums (ActivityType)
├── repo/             # ReactiveCrudRepository with @Query methods
└── service/          # ActivityFeedService (cache + CB orchestration), ActivityFeedMapper
```

## Key Conventions

- **Lombok for DTOs** — DTOs use `@Data`, `@NoArgsConstructor`, and `@AllArgsConstructor` (where needed) instead of handwritten getters/setters (see `ActivityFeedItemDto`, `ActivityFeedPageDto`). Follow this style when adding new DTOs.
- **Mapper is a package-private utility class** — `ActivityFeedMapper` is `final` with a private constructor and static methods. New mappers should follow the same pattern.
- **Repository uses `default` methods for conditional queries** — `ClientActivityRepository.findPage()` / `count()` delegate to separate `@Query` methods based on whether a filter is null. Extend this pattern for new filters rather than building dynamic SQL.
- **Error responses use RFC 7807 `ProblemDetail`** — all exception handlers in `GlobalExceptionHandler` return `Mono<ResponseEntity<ProblemDetail>>`. Add new handlers there, not in controllers.
- **Redis serialisation is type-specific** — `RedisConfig` creates a dedicated `ReactiveRedisTemplate<String, ActivityFeedPageDto>` with Jackson + JavaTimeModule. New cached types need their own template bean.
- **Cache keys**: `crm:activity:feed:{clientId}:{TYPE|_ALL_}:p{page}:s{size}` (see `ActivityFeedService.buildCacheKey`).

## Build & Test

```bash
# Build (requires JDK 17+)
./mvnw clean verify

# Run locally (needs Postgres on :5432 and Redis on :6379; schema.sql auto-runs)
./mvnw spring-boot:run

# Run only the controller slice test (no DB/Redis needed)
./mvnw test -Dtest="ClientActivityFeedControllerTest"
```

- Tests use **`@WebFluxTest` slice** with `@MockBean` for `ActivityFeedService` — no containers needed. New controller tests should follow `ClientActivityFeedControllerTest` as the template.
- The DB schema (including demo data) is in `src/main/resources/schema.sql` and is applied on every startup (`spring.sql.init.mode=always`).

## External Dependencies at Runtime

| Dependency             | Purpose          | Config keys                          |
|------------------------|------------------|--------------------------------------|
| **PostgreSQL** (R2DBC) | Activity storage | `spring.r2dbc.url/username/password` |
| **Redis**              | Cache layer      | `spring.data.redis.host/port`        |

## Adding a New Feature Checklist

1. Domain entity in `domain/` mapped with `@Table` + `@Column` annotations (not JPA).
2. Repository extending `ReactiveCrudRepository` with `@Query` native SQL in `repo/`.
3. Service in `service/` returning `Mono`/`Flux`; wrap DB calls with `CircuitBreakerOperator.of(...)`.
4. Mapper as a package-private static utility in `service/`.
5. Controller in `api/` returning reactive types; use `@Validated` + Jakarta constraints for input.
6. Register exception cases in `GlobalExceptionHandler` if new error types surface.
7. Add a reactive massaging Kafka layer
8. Perform performance testing with simple API hits and do a permutation and combination on how the systems are performing with different tech stacks.
9. Connect to a local database as well as in a cloud database like AWS.

