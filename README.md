# PrepTrack

**AI-Enhanced DSA Practice & Spaced Repetition Platform**

PrepTrack helps software engineers systematically prepare for Data Structures and Algorithms interviews using:

- DSA problem catalog and personal study list (`My Problems`)
- Attempt logging (result, confidence, assistance level, approach notes, solution code)
- SM-2 spaced repetition flashcard reviews
- Progress dashboard, topic mastery, and analytics
- Planned AI-assisted code evaluation and semantic search (Phase 3)
- Strict multi-user data isolation

For detailed backend/frontend layout, placement rules, verified REST endpoints, and centralized theme tokens, see **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**.

---

## Core Learning Loop

```text
Discover / Save Problem → Log Attempt → SM-2 Schedule → Flashcard Review → Dashboard & Analytics → Attempt Again
```

---

## Tech Stack (Actual Versions)

### Backend (`backend/preptrack/`)
- **Java 21** · **Spring Boot 3.5.6** · **Maven Wrapper**
- **Spring Security** + **JWT (`jjwt 0.13.0`)**
- **Spring Data JPA / Hibernate** · **PostgreSQL** · **Flyway** (`V1`–`V4`)
- **Springdoc OpenAPI (`2.8.13`)** · **Actuator** · **Thymeleaf** · **Mailtrap (`1.5.0`)**

### Frontend (`frontend/preptrack-ui/`)
- **Angular `^22.1.0`** (standalone components, signals, lazy-loaded routes)
- **Angular Material / CDK `^22.1.0`** · **Tailwind CSS `^4.3.3`** · **TypeScript `~6.0.2`**
- Centralized dark-first **Obsidian Tech Theme** (`frontend/preptrack-ui/preptrack-theme.scss`)

### Planned (Phases 3–5)
- Spring AI (check Boot 3.5.x compatibility before adding; see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)), pgvector, AES-GCM BYOK keys, Resilience4j
- Testcontainers, ArchUnit, Playwright, OpenTelemetry, Prometheus/Grafana
- Redis caching & rate limiting, transactional outbox, k6 load testing

---

## Project Structure

```text
PrepTrack/
├── docs/
│   └── ARCHITECTURE.md       # Backend, frontend, API map, placement rules, theme guide
├── backend/preptrack/        # Spring Boot API (vertical-slice + CQRS-lite)
│   └── src/main/
│       ├── java/com/suryansh/preptrack/core/
│       │   ├── config/, email/, exception/, security/, shared/
│       │   └── features/     # auth/, problems/, attempt/, reviews/, dashboard/
│       └── resources/
│           └── db/migration/ # V1–V4 Flyway migrations
└── frontend/preptrack-ui/    # Angular 22 standalone UI
    ├── preptrack-theme.scss  # Obsidian Tech Theme tokens & utility classes
    └── src/app/
        ├── core/             # config/, guards/, interceptors/, services/
        ├── layout/           # auth-layout, main-layout, navbar, sidebar
        ├── shared/           # components/ (confirm-dialog, error-alert, spinner, toast-container), models/ (commonTypes.ts)
        └── features/         # auth/, dashboard/, problems/, attempts/, reviews/, analytics/
```

---

## REST API Summary

All API endpoints are documented in full inside [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#3-verified-rest-api-map):

- **Auth:** `/api/v1/auth/*` (register, login, refresh, logout, logout-all, all-session, me, verify-email, resend-verification, forgot/reset/change password)
- **Problems:** `/api/v1/problems` (`GET`, `POST`, `/bulk`, `/{id}`)
- **User Problems:** `/api/v1/me/problems` (`GET`, `POST`, `PUT`, `DELETE /{problemId}`)
- **Attempts:** `/api/v1/attempts` (`GET`, `POST`, `PUT`, `/{id}`, `/problems/{problemId}`)
- **Reviews:** `/api/v1/me/reviews/due|upcoming|history`, `/api/v1/me/problems/{problemId}/review`, `POST /api/v1/problems/{problemId}/review`, `POST /api/v1/problems/{problemId}/review/skip`
- **Dashboard:** `/api/v1/me/dashboard`, `/progress`, `/topics`, `/activity`

---

## Development Roadmap

### Phase 1 — Authentication & Security (`Completed`)
- [x] Registration, login, email verification, resend verification
- [x] JWT auth, refresh token flow, logout, logout-all, active sessions
- [x] Forgot / reset / change password
- [x] Angular auth guards, JWT refresh interceptor, auth pages & layouts

### Phase 2 — Core Domain & Spaced Repetition (`Mostly Complete`)
- [x] Flyway migrations (`V1`–`V4`: auth, `catalog_problem`, `user_problem`, `attempt`, `review_schedule`, `review_history`)
- [x] Problem catalog CRUD, bulk add, search & filtering
- [x] My Problems API & UI (save, list, archive/unarchive, remove)
- [ ] Inline edit UI for personal notes in My Problems
- [x] Log attempt API & modal (result, confidence, assistance, notes, solution code)
- [x] Problem Attempt History page (view & delete)
- [ ] Edit attempt UI
- [x] SM-2 calculation (`SpacedRepetitionCalculator`), due/upcoming/history APIs, skip (+1d)
- [ ] Parameterized unit tests for `SpacedRepetitionCalculator`
- [x] Dashboard, Flashcard review queue, and lazy-loaded Analytics page
- [x] Centralized `<pt-error-alert>` and `<pt-confirm-dialog>` shared components

### Phase 3 — AI Layer (`Planned`)
- [ ] AI code evaluation with structured responses
- [ ] BYOK API-key management with AES-GCM credential encryption
- [ ] AI evaluation history
- [ ] pgvector integration & semantic search over previous approaches
- [ ] Resilience4j circuit breaker, AI rate limiting, and failure-isolated processing

The AI layer remains **additive**: an external AI provider failure must never block core attempt or review writes.

### Phase 4 — Analytics, Observability & Production Hardening (`Planned`)

#### Analytics & UX
- [ ] Advanced topic analytics & weak-topic detection
- [ ] Learning trends & richer review history visualizations (`/analytics`)
- [ ] Data export (CSV/JSON study & attempt history)
- [x] Route lazy-loading (`loadComponent`) for new feature pages (`analytics`, `problem-attempts`, `my-problems`)
- [ ] Lazy-load remaining routes, bundle budgeting, and `@angular/cdk/scrolling` virtual scroll for large catalogs

#### Testing & Architecture Rigor
- [ ] ArchUnit rules (vertical slice isolation + tenant-isolation enforcement on user-owned repositories)
- [ ] Testcontainers PostgreSQL integration suite (API + Flyway + repository tests)
- [ ] Frontend E2E critical-path tests (Playwright: auth → log attempt → flashcard review)

#### Observability & CI/CD
- [ ] Structured JSON logging with `traceId` / `userId` MDC correlation
- [ ] OpenTelemetry tracing + Micrometer / Prometheus + Grafana dashboards (p50/p95/p99 latency, error rates)
- [ ] Automated CI/CD pipeline (build, unit/integration tests, ArchUnit, Docker image) & production deployment

### Phase 5 — High-Scale Systems, Concurrency & Distributed Patterns (`Planned`)

#### Caching & Rate Limiting (Redis)
- [ ] Redis cache-aside for dashboard summaries & problem catalog with TTL + event-driven invalidation on new attempts/reviews
- [ ] Cache stampede protection (single-flight / lock or probabilistic early expiration)
- [ ] Distributed rate limiting (Redis sliding window / token bucket) per user & IP on auth and AI endpoints

#### Database Internals & Concurrency Safety
- [ ] Keyset (cursor-based) pagination for high-volume attempt/activity timelines (replacing deep `OFFSET` scans)
- [ ] Query tuning with PostgreSQL `EXPLAIN ANALYZE`, composite/partial indexes, and HikariCP pool sizing
- [ ] Optimistic locking (`@Version`) on `ReviewSchedule` to prevent lost updates on concurrent review submissions
- [ ] `Idempotency-Key` support on mutating endpoints (`POST /attempts`, `POST /reviews`)

#### Async Processing & Resilience
- [ ] Transactional Outbox pattern + Kafka / Redis Streams consumer for async AI code evaluations and email notifications
- [ ] Dead-Letter Queue (DLQ) + idempotent consumer handling with exponential backoff & jitter
- [ ] Load & stress testing with **k6** (benchmarking p95/p99 latency and throughput before/after Redis caching & indexing)

---

## Local Development

### 1. Start PostgreSQL
```bash
docker run --name preptrack-db \
  -e POSTGRES_DB=preptrack \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -d postgres:16
```
*(Use `pgvector/pgvector:pg16` when working on Phase 3 semantic search.)*

### 2. Backend
```powershell
cd backend/preptrack
.\mvnw.cmd spring-boot:run
```
Flyway runs pending migrations automatically on startup.

### 3. Frontend
```powershell
cd frontend/preptrack-ui
npm install
npm start
```
Runs at `http://localhost:4200`.

---

## Git Branching

- `main` ← `feature/phase-1-auth`, `feature/phase-2-core-domain-spaced-repetition`, `feature/phase-3-ai`, `feature/phase-4-analytics`
- Use small, scoped conventional commits (`feat(scope): ...`, `fix(scope): ...`, `refactor(scope): ...`, `docs: ...`).

---

## Project Philosophy

- Simple architecture over unnecessary abstraction
- Database-enforced integrity + owner scoping on every user-owned query
- Derived stats computed at read time, not duplicated in core tables
- Additive side features (AI/email failures never break core saves)
