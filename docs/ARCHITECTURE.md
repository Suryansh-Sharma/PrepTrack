# PrepTrack Architecture

Single source of truth for where code lives, how features are structured, and which shared utilities/theme classes to reuse. Follow this guide when adding new code (both humans and AI assistants).

---

## 1. High-Level Overview

```mermaid
flowchart LR
    UI["Angular 22 UI (standalone + signals)"] -->|REST / JSON + JWT| API["Spring Boot 3.5.6 API (Java 21)"]
    API -->|JPA / JPQL / Native SQL| DB["PostgreSQL (Flyway V1-V4)"]
    API -->|Email templates| Mail["Mailtrap + Thymeleaf"]
```

- **Backend:** `backend/preptrack/` — Java 21, Spring Boot 3.5.6, Spring Security + JWT (`jjwt 0.13.0`), Spring Data JPA, PostgreSQL, Flyway, Springdoc OpenAPI (`2.8.13`), Actuator, Thymeleaf + Mailtrap (`1.5.0`).
- **Frontend:** `frontend/preptrack-ui/` — Angular `^22.1.0` (standalone components, signals, `@if`/`@for` control flow), Angular Material / CDK `^22.1.0`, Tailwind CSS `^4.3.3`, TypeScript `~6.0.2`.
- **Note on AI dependencies:** `backend/preptrack/pom.xml` has `<spring-ai.version>2.0.0</spring-ai.version>` declared as a property, with no Spring AI starter dependency added yet. Re-check compatibility with Spring Boot 3.5.x before starting Phase 3 (Spring AI 1.x targets Boot 3.x; Spring AI 2.x targets Boot 4.x).

---

## 2. Backend Architecture (Vertical Slice + CQRS-Lite)

Root package: `com.suryansh.preptrack.core`

```text
backend/preptrack/src/main/java/com/suryansh/preptrack/core/
├── config/           # App-wide configuration (Async, etc.)
├── email/            # Email sending + Thymeleaf integration
├── exception/        # GlobalExceptionHandler & custom exceptions
├── security/         # SecurityConfiguration, JWT filter/service, CurrentUserService
├── shared/
│   ├── dto/          # PageResponse<T>
│   └── request/      # PageRequest, PageableQuery, SortDirectionRequest
└── features/
    ├── auth/         # command/, controller/, domain/, event/, listener/, query/, security/
    ├── problems/     # command/, controller/, domain/, query/
    ├── attempt/      # command/, controller/, domain/, query/
    ├── reviews/      # command/, controller/, domain/, query/, util/ (SpacedRepetitionCalculator)
    └── dashboard/    # controller/, query/
```

### Inside Each Feature
| Folder | Responsibility |
| --- | --- |
| `controller/` | Transport only: routing, `@Valid`, `@RequestBody`, delegating to a handler. No business logic or SQL. |
| `command/` | Write operations (`*Command` record + `*Handler` service, `@Transactional`). |
| `query/` | Read operations (`*Query` + handler + response DTO records, `@Transactional(readOnly = true)`). |
| `domain/` | JPA entities and `domain/repository/` Spring Data repositories. |
| `util/` | Pure domain logic with zero Spring/DB dependencies (e.g. `SpacedRepetitionCalculator`). |

### Backend Conventions
- **Owner scoping:** Always scope user-owned queries/commands using `CurrentUserService` (`getUserId()` / `getUser()`). Never trust a `userId` from the request body.
- **Queries:** Prefer explicit JPQL `@Query(...)` (or native SQL for DB date functions) over long derived method names. Use `SELECT new com.suryansh...Dto(...)` projections to avoid N+1 lazy loads.
  - JPQL does not read Java `import` statements, so constructor projections require the full package name.
  - Use `CAST(NULL AS integer)` instead of a bare `null` literal in Hibernate 6 `SELECT new`.
- **Pagination:** Return `PageResponse<T>` (`content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`).
- **Migrations:** Flyway files live in `backend/preptrack/src/main/resources/db/migration/` (`V1__create_auth_tables.sql` through `V4__add_review_history.sql`). Never edit an applied migration; always add a new `V<N>__*.sql`.
- **Code style:** Top-level imports only (no inline FQNs in Java signatures/fields), `camelCase` controller method names, constructor injection.
- **Verify:** `.\mvnw.cmd clean compile` from `backend/preptrack/`.

---

## 3. Verified REST API Map

| Feature | Base / Endpoint | Method | Notes |
| --- | --- | --- | --- |
| Auth | `/api/v1/auth/register` | `POST` | Register user |
| Auth | `/api/v1/auth/login` | `POST` | Issue JWT + refresh token |
| Auth | `/api/v1/auth/refresh` | `POST` | `@RequestBody RefreshTokenCommand` |
| Auth | `/api/v1/auth/logout` | `POST` | `@RequestBody RefreshTokenCommand` |
| Auth | `/api/v1/auth/logout-all` | `POST` | Revoke all sessions |
| Auth | `/api/v1/auth/all-session` | `GET` | List active sessions |
| Auth | `/api/v1/auth/me` | `GET` | Current user profile |
| Auth | `/api/v1/auth/resend-verification` | `POST` | Resend email verification |
| Auth | `/api/v1/auth/verify-email` | `POST` | Verify email token |
| Auth | `/api/v1/auth/forgot-password` | `POST` | Send reset link |
| Auth | `/api/v1/auth/reset-password` | `POST` | Reset with token |
| Auth | `/api/v1/auth/change-password` | `POST` | Change password (authenticated) |
| Problems | `/api/v1/problems` | `GET`, `POST` | Paginated search / create |
| Problems | `/api/v1/problems/bulk` | `POST` | Bulk create |
| Problems | `/api/v1/problems/{id}` | `GET`, `PUT`, `DELETE` | Single problem CRUD |
| User Problems | `/api/v1/me/problems` | `GET`, `POST`, `PUT` | List / bookmark / update archive & notes |
| User Problems | `/api/v1/me/problems/{problemId}` | `DELETE` | Remove from personal list |
| Attempts | `/api/v1/attempts` | `GET`, `POST`, `PUT` | List mine / create / update |
| Attempts | `/api/v1/attempts/{id}` | `GET`, `DELETE` | Read / delete single attempt |
| Attempts | `/api/v1/attempts/problems/{problemId}` | `GET` | Paginated attempts for a problem |
| Reviews | `/api/v1/me/reviews/due` | `GET` | Due flashcard queue |
| Reviews | `/api/v1/me/reviews/upcoming` | `GET` | Upcoming reviews |
| Reviews | `/api/v1/me/reviews/history` | `GET` | Paginated review history |
| Reviews | `/api/v1/me/problems/{problemId}/review` | `GET` | Schedule for one problem |
| Reviews | `/api/v1/problems/{problemId}/review` | `POST` | Complete review (SM-2) |
| Reviews | `/api/v1/problems/{problemId}/review/skip` | `POST` | Push `nextReviewDate` by +1 day |
| Dashboard | `/api/v1/me/dashboard` | `GET` | Overview, today, weakest topics, recent |
| Dashboard | `/api/v1/me/dashboard/progress` | `GET` | Time-series by `period` |
| Dashboard | `/api/v1/me/dashboard/topics` | `GET` | Per-topic solved/accuracy |
| Dashboard | `/api/v1/me/dashboard/activity` | `GET` | Paginated activity timeline |

---

## 4. Frontend Architecture (Feature-Based Angular 22)

```text
frontend/preptrack-ui/src/app/
├── core/                         # Singleton app infrastructure (imported once / providedIn: 'root')
│   ├── config/app.config.ts
│   ├── guards/                   # auth.guard.ts, guest.guard.ts
│   ├── interceptors/             # auth.interceptor.ts (JWT attach + 401 refresh)
│   └── services/                 # toast.service.ts
├── layout/                       # App shell components
│   ├── auth-layout-component/    # Guest / public auth wrapper
│   ├── main-layout-component/    # Authenticated wrapper
│   ├── navbar-component/
│   └── sidebar-component/
├── shared/                       # Reusable, feature-agnostic building blocks
│   ├── components/
│   │   ├── spinner/              # <pt-spinner [size]="40" [thickness]="4" />
│   │   └── toast-container/      # Global toast outlet
│   └── models/
│       └── commonTypes.ts        # TIMEZONES, PageResponse<T>
├── features/
│   ├── auth/                     # models/, pages/, services/
│   ├── dashboard/                # dashboard.ts/html, models/, services/
│   ├── problems/                 # models/, pages/ (problem-list, my-problems), services/ (problem, user-problem)
│   ├── attempts/                 # components/ (log-attempt-modal), models/, pages/ (problem-attempts), services/
│   ├── reviews/                  # models/, pages/ (flashcards), services/
│   └── analytics/                # pages/ (analytics) — lazy-loaded
└── app.routes.ts
```

### Placement Rules — "Where Does New Code Go?"
| You are adding... | Put it in... |
| --- | --- |
| A model/type used by **2+ features** (like `PageResponse<T>`) | `src/app/shared/models/commonTypes.ts` (never import from another feature's `models/`) |
| A UI component used by **2+ features** (like spinner, error alert, confirm dialog) | `src/app/shared/components/<name>/` |
| An app-wide guard, interceptor, or singleton service | `src/app/core/` |
| A feature-specific API service | `src/app/features/<feature>/services/<name>.service.ts` |
| A feature-specific modal/widget | `src/app/features/<feature>/components/<name>/` |
| A routed page | `src/app/features/<feature>/pages/<name>/` (prefer `loadComponent` in `app.routes.ts`) |
| Shell/navigation chrome | `src/app/layout/` |

### Frontend Conventions
- **Standalone components + Signals:** Use `signal()` for local state, `computed()` for derived state, `input()`/`output()` for component contracts, and `inject()` for DI.
- **Control flow:** Use `@if` / `@else if` / `@else` / `@for (...; track id)` / `@let`.
- **RxJS cleanup:** Use `.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => ...))` in methods outside the constructor.
- **Member order in `.ts` components:**
  1. Injected dependencies (`private readonly`)
  2. Inputs / Outputs (`input()`, `output()`)
  3. Signals, `computed()`, and forms
  4. Lifecycle hooks (`ngOnInit`)
  5. Public methods (template handlers)
  6. Private helpers
- **Typed forms:** Prefer `NonNullableFormBuilder` for reactive forms.
- **Lazy loading:** Use `loadComponent` in `app.routes.ts` for new feature pages.
- **No dead folders:** Create folders only when adding files to them.
- **Verify:** `npx ng build --configuration development` from `frontend/preptrack-ui/`.

---

## 5. Centralized Theme (`frontend/preptrack-ui/preptrack-theme.scss`)

Loaded via `@use '../preptrack-theme.scss';` in `src/styles.scss`. **Obsidian Tech Theme (dark-first).**

### CSS Cascade Rule (Important!)
Tailwind v4 places utilities (`p-*`, `m-*`, `gap-*`, `space-y-*`) in `@layer utilities`. Any **unlayered** CSS reset (`* { margin: 0; padding: 0; }`) beats Tailwind utilities—so resets in `preptrack-theme.scss` must stay inside `@layer base { ... }`.

### Design Tokens (`:root`)
- **Surfaces:** `--bg-space` (`#090d16`), `--bg-surface` (`#111827`), `--bg-card` (`#1f2937`), `--bg-hover` (`#2d3748`)
- **Borders:** `--border-muted`, `--border-active`, `--border-focus`
- **Text:** `--text-primary` (`#f8fafc`), `--text-secondary` (`#94a3b8`), `--text-muted` (`#64748b`), `--text-disabled`
- **Brand:** `--color-primary` (`#6366f1`), `--color-primary-hover`, `--color-primary-glow`, `--color-accent` (`#06b6d4`), `--color-accent-glow`
- **Semantic:** `--color-success` / `--bg-success-dim` / `--border-success-dim`, `--color-warning` / `--bg-warning-dim` / `--border-warning-dim`, `--color-danger` / `--bg-danger-dim` / `--border-danger-dim`
- **Typography:** `--font-sans` (Inter), `--font-mono` (JetBrains Mono)

### Reusable Classes Already Available (Check Before Writing Custom Styles)
- **Buttons:** `.btn`, `.btn-primary`, `.btn-secondary`, `.btn-ghost`, `.btn-cyber`
- **Layout / Cards:** `.app-layout`, `.app-header`, `.app-sidebar`, `.app-main`, `.card`, `.card-hoverable`, `.card-grid`, `.metric-card`
- **Forms:** `.form-group`, `.form-label`, `.form-control`, `select.form-control` (includes `color-scheme: dark`), `textarea.form-control-code`, `.field-error`, `.search-wrapper`
- **Domain UI:** `.badge-difficulty` (`.easy` / `.medium` / `.hard`), `.confidence-picker-container`, `.keyboard-legend`, `.heatmap-container`
- **States:** `.skeleton-card`, `.skeleton-text`, `.empty-state` (`.empty-icon`, `.empty-title`, `.empty-description`)
- **Known gaps to centralize next:** `<pt-error-alert>` (replaces duplicated inline danger boxes, and fixes broken `bg-danger-dim text-danger` classes in `problem-list-page.html`) and `<pt-confirm-dialog>` (for delete/remove actions).

---

## 6. Testing Strategy (Planned / Growing)

- **Backend unit tests:** Pure logic (`SpacedRepetitionCalculator` parameterized cases).
- **Backend integration tests:** Testcontainers PostgreSQL (Flyway + repositories + owner scoping).
- **Architecture tests:** ArchUnit (vertical-slice isolation, owner-scoped repositories).
- **Frontend E2E:** Playwright critical path (login → log attempt → flashcard review).
