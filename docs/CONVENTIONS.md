# Famari Advanced: coding conventions

Famari Advanced is the Spring Boot + Angular + PostgreSQL version of the PHP/Laravel Famari system (`D:\ndondo\famari`).
Every module follows the same layout so any developer can find things quickly. Read this before adding code.

---

## 1. Repository layout

```
famari-advanced/
├── backend/                 Maven multi-module project (Java 21, Spring Boot 3.5)
│   ├── pom.xml              parent: versions, module list, shared plugins
│   ├── common-module/       shared code used by every module (no business logic)
│   ├── uaa-module/          users, roles, permissions, JWT security, audit log
│   ├── notification-module/ SMS (Oval SMS gateway) and SMS settings
│   ├── hr-module/           employees, attendance, payroll, ZKTeco devices
│   ├── customer-module/     customers, orders
│   ├── inventory-module/    items, suppliers, stock movements
│   ├── fleet-module/        vehicles, drivers
│   ├── trip-module/         trips
│   ├── fuel-module/         fuel records, fuel stations
│   ├── tracking-module/     GPS devices, GPS data, tracked trips, fuel sensors
│   ├── workshop-module/     maintenance, schedules, requests, spare parts, purchase orders, job cards, requisitions
│   ├── accounting-module/   chart of accounts, journals, AR/AP, bank, assets, budgets, tax, currency
│   ├── finance-module/      income, expenses, revenue, cash receipts
│   ├── dashboard-module/    dashboard and cross-module reports
│   └── app/                 Spring Boot entry point + application.yml (the only runnable jar)
├── frontend/                Angular 22 (standalone components, signals, Bootstrap 5, Leaflet, Chart.js)
└── docs/                    this file, ENTITY_MAP.md, PERMISSIONS.md, reports
```

Module dependency order (a module may only use modules above it):
`common → uaa → notification → hr → customer → inventory → fleet → trip/fuel/tracking → workshop → accounting → finance → dashboard → app`
(exact `<dependency>` lists are in each module's `pom.xml`).

---

## 2. Backend package layout (inside every module)

Packages go **module → layer → feature**:

```
com.famari.<module>.
    controller.<feature>     REST controllers (the API "presentation" layer)
    dto.<feature>            request DTOs (*RequestDto) and response DTOs (*ResponseDto)
    entity.<feature>         JPA entities (extend BaseEntity)
    enums.<feature>          enums stored as UPPER_CASE strings
    repository.<feature>     Spring Data repositories
    mapper.<feature>         entity -> DTO mappers (@Component)
    service.<feature>        service interfaces
    serviceimpl.<feature>    service implementations
    constants / config / util  module-only helpers (shared helpers go to common-module/util)
```

Example (fleet, vehicle): `com.famari.fleet.controller.vehicle.VehicleController`,
`com.famari.fleet.dto.vehicle.VehicleRequestDto`, `com.famari.fleet.service.vehicle.VehicleService`,
`com.famari.fleet.serviceimpl.vehicle.VehicleServiceImpl`, `com.famari.fleet.mapper.vehicle.VehicleMapper`.

Reference implementations to copy from:
- `uaa-module`: `controller/user/UserController`, `service/user/UserService`, `serviceimpl/user/UserServiceImpl`, `mapper/user/UserMapper`
- `notification-module`: SMS settings (single-row settings + external HTTP call)

---

## 3. common-module (use it, do not duplicate it)

| Package | What it holds |
|---|---|
| `entity.BaseEntity` | `id`, `createdAt`, `createdBy`, `updatedAt`, `updatedBy`. Filled automatically by JPA auditing (`createdBy` = signed-in user's email, or `SYSTEM`). Every entity extends it. |
| `constants.ResponseCode` | numeric API codes: 6000 SUCCESS, 6001 INVALID_REQUEST, 6002 BAD_REQUEST, 6003 UNAUTHORIZED, 6004 NO_RECORD_FOUND, 6005 FAILURE, 6006 DUPLICATE, 6007 DATA_IN_USE, 6008 METHOD_NOT_ALLOWED, 6009 RESTRICTED_ACCESS, 6010 INVALID_STATE, 6011 INSUFFICIENT_STOCK, 6012 EXTERNAL_SERVICE_ERROR, 6013 ACCOUNT_DISABLED, 6014 INVALID_TOKEN, 6015 EMAIL_NOT_VERIFIED, 6016 PASSWORD_CHANGE_REQUIRED |
| `constants.ResponseMessage` | standard texts (CREATED, UPDATED, DELETED, NOT_FOUND…) |
| `constants.AppConstants` | `API_V1 = "/api/v1"`, paging defaults, `DEFAULT_CURRENCY = "TZS"` |
| `constants.RoleName`, `constants.PermissionCode` | role names and the 63 permission codes |
| `response.Response<T>` | one object: `{status, code, description, data}` |
| `response.ListResponse<T>` | unpaged list: `{status, code, description, totalElements, data[]}` |
| `response.PageResponse<T>` | paged list: `{…, data[], pageNumber (0-based), pageSize, totalElements, totalPages, hasNext, hasPrevious}` |
| `response.ErrorResponse` | every failure: `{status:false, code, description, errors[{field,message,rejectedValue}], path, timestamp}` |
| `exception.*` | throw these; `GlobalExceptionHandler` turns them into `ErrorResponse` |
| `security.LoggedUser` | the signed-in user: `getId()`, `getUsername()` (email), `getInfo()` (Optional), `require()` |
| `security.RequiredPermission` | marks the permission an endpoint will need (identification only, see §6) |
| `audit.AuditTrail` | write an audit-log line from any module: `log(action, details)`, `log(action, modelType, modelId, details)`, `logChange(...)` |
| `dto.LookupDto` | `{id, name, code}` for dropdowns |
| `util.*` | `PageUtil`, `SpecificationUtil` (search/equal/in/dateBetween; dotted paths join), `MoneyUtil` (2-dp math), `DateUtil`, `ReferenceNumberUtil` (e.g. `JC-2026-0001`), `PhoneNumberUtil.toInternational` (255…), `StringUtil`, `JsonUtil`, `RequestUtil` |

Exceptions and their HTTP status / code:

| Throw | HTTP | code |
|---|---|---|
| `ResourceNotFoundException("Vehicle", id)` | 404 | 6004 |
| `DuplicateResourceException(msg)` | 409 | 6006 |
| `BadRequestException(msg)` | 400 | 6002 |
| `InvalidStateException(msg)` (wrong workflow status, e.g. approving an approved requisition) | 422 | 6010 |
| `DataInUseException(msg)` (delete blocked by children) | 409 | 6007 |
| `ExternalServiceException(msg)` (SMS gateway, device…) | 502 | 6012 |
| `UnauthorizedException` / `ForbiddenException` | 401 / 403 | 6003 / 6009 |

Bean Validation errors become 400 + `errors[]`; a PostgreSQL unique violation becomes 409 DUPLICATE; a foreign-key violation on delete becomes 409 DATA_IN_USE. You do not need try/catch for these.

---

## 4. Backend rules

### Controllers
- `@RestController @RequiredArgsConstructor @RequestMapping(AppConstants.API_V1 + "/<module>/<resource>")`, `@Tag(name = "...")`, `@Operation(summary = "...")` on each method.
- Return **only** `Response<T>`, `ListResponse<T>` or `PageResponse<T>`; never an entity. Controllers hold no logic: one call to a service.
- Standard endpoints for a resource:

  | Method | Path | Returns |
  |---|---|---|
  | GET | `/` with `search`, filters, `page` (0-based), `size`, `sortBy`, `direction` | `PageResponse<XResponseDto>` |
  | GET | `/lookup` | `ListResponse<LookupDto>` (dropdowns) |
  | GET | `/{id}` | `Response<XResponseDto>` (detail DTO may include child lists as DTOs) |
  | POST | `/` (`@ResponseStatus(CREATED)`) | `Response<XResponseDto>` |
  | PUT | `/{id}` | `Response<XResponseDto>` |
  | DELETE | `/{id}` | `Response<Void>` |
  | POST or PATCH | `/{id}/<action>` (approve, reject, complete, assign…) | `Response<XResponseDto>` |
  | GET | `/stats`, `/summary`… | `Response<XStatsDto>` |

- Messages: reuse the PHP success messages where sensible (e.g. `"Vehicle created successfully"`).

### DTOs
- Request DTOs: `XRequestDto` with Jakarta validation (`@NotBlank`, `@NotNull`, `@Size`, `@Positive`, `@Email`, `@PastOrPresent`…), copying the rules of the PHP `$request->validate([...])`. Related records come in as ids (`vehicleId`, `driverId`).
- Response DTOs: `XResponseDto`, flat. Related records go out as `xxxId` + `xxxName` (or a small nested summary DTO), **never** an entity, so JSON can never recurse. Lombok `@Data @Builder @NoArgsConstructor @AllArgsConstructor`.
- **All GET endpoints return DTOs.**

### Entities and repositories
- Entities and repositories for every PHP table already exist (generated from the MySQL dump, see `docs/ENTITY_MAP.md`). Add fields or query methods if the logic needs them; do not rename columns.
- Relations are `@ManyToOne(fetch = LAZY)`. Map them inside a `@Transactional(readOnly = true)` service method (`spring.jpa.open-in-view` is **off**), or use `@EntityGraph` / `JOIN FETCH` in the repository to avoid N+1 queries on lists.
- Enums: `@Enumerated(EnumType.STRING)`, constants UPPER_CASE. PHP lower-case values (`in_progress`) map to `IN_PROGRESS`.
- Search with `JpaSpecificationExecutor` + `SpecificationUtil`.
- Money: `BigDecimal` + `MoneyUtil`. Dates: `LocalDate` / `LocalDateTime` (time zone Africa/Dar_es_Salaam).

### Services
- Interface in `service.<feature>`, implementation `XServiceImpl` in `serviceimpl.<feature>`, `@Service @RequiredArgsConstructor @Slf4j`.
- `@Transactional` on writes, `@Transactional(readOnly = true)` on reads. Services return DTOs.
- Business rules from the PHP controllers move here (status changes, stock deduction, totals, reference numbers, SMS…).
- Cross-module: inject the other module's **repository** (or service, if it exists) through the module dependency; never copy entities.
- Audit important actions with `AuditTrail` (create/update/delete/approve/reject…), as the PHP `AuditService` did.
- SMS: inject `com.famari.notification.service.sms.SmsService`. It never throws; check `SmsResultDto.success` and log failures.

### Security
- Every endpoint needs a valid JWT except the public paths in `SecurityConstants.PUBLIC_PATHS` and `app.security.public-paths` (the GPS device endpoint).
- `@RequiredPermission(PermissionCode.X)` on each endpoint **identifies** the permission it will need. It is **not enforced yet**; enforcement is a later step (see `docs/PERMISSIONS.md`).

### Naming
- Java: classes `PascalCase`, fields `camelCase`, constants `UPPER_SNAKE`. Database: `snake_case` (Hibernate naming does it).
- URLs: lower-case, plural, kebab-case: `/api/v1/workshop/job-cards/{id}/approve`.

---

## 5. Frontend layout and rules

```
frontend/src/app/
├── core/          singletons: auth (service, guards, models, token storage), interceptors, CrudService,
│                  NotificationService (toasts), ConfirmService (dialogs), API models, utils
├── shared/        reusable UI: page-header, status-badge, pagination, modal, field-error, loading,
│                  empty-state, stat-card, map (Leaflet), chart (Chart.js); pipes humanize, money;
│                  utils: PagedList, statusColor, placeholder()
├── layout/        main layout (sidebar + top bar), auth layout, menu.ts (sidebar items)
└── features/<feature>/
        <feature>.routes.ts     lazy routes of the feature (already wired in app.routes.ts)
        models/                 TypeScript interfaces mirroring the backend DTOs
        services/               one service per API resource (extend CrudService when it fits)
        <screen folders>/       list, form, detail components
```

Rules:
- Standalone components, `inject()`, signal state (`signal`, `computed`). Keep component state in signals so screens update correctly.
- Built-in control flow (`@if`, `@for`, `@switch`); Reactive forms (`NonNullableFormBuilder`).
- Lists: `PagedList` + `<app-pagination>`; search box calls `list.search()`, filters call `list.setFilter()`.
- Errors: `notify.httpError(err)` (the interceptor already shows network, 403 and 5xx errors); field errors from `fieldErrors(err)` go to `<app-field-error [server]>`.
- Confirm deletes and workflow actions with `ConfirmService.ask()`; ask for remarks with `ConfirmService.prompt()`.
- Status values: `<app-status-badge [status]="x.status" />`. Money: `| money`. Enum text: `| humanize`.
- Maps: `<app-map [markers] [polylines] (mapClick)>` from `shared/components/map`.
- Charts: `<app-chart type="line" [data]>` from `shared/components/chart`.
- File names: `kebab-case.component.ts` with class `XxxComponent`; pages use `templateUrl`, small components may inline the template.
- API base URL comes from `environment.apiUrl` (`http://localhost:8090/api/v1` in development).
- Permission codes are on menu items and can be checked with `auth.can('fleet.create')`, but screens do **not** hide anything by permission yet (only the Admin menu is limited to super_admin/admin, as in the PHP app).

---

## 6. Permissions (identified, not enforced)

Roles and permissions are copied from the PHP seeder (`PermissionCatalog`), seeded at start-up, included in the JWT and in `GET /api/v1/auth/me`.
Each endpoint carries `@RequiredPermission(...)`. To enforce later: add an aspect or a `@PreAuthorize("hasAuthority('fleet.create')")` check per endpoint, and hide UI elements with `auth.can(...)`.
See `docs/PERMISSIONS.md` for the full list per role.

---

## 7. Build and run

Backend (from `backend/`):
```
mvn -q compile                       # compile everything
mvn -q install -DskipTests           # build all module jars
mvn -pl app spring-boot:run -Dspring-boot.run.profiles=dev
```
Environment variables: `DB_URL` (default `jdbc:postgresql://localhost:5432/famari_advanced`), `DB_USERNAME`, `DB_PASSWORD`,
`JWT_SECRET` (32+ characters, required outside the dev profile), `ADMIN_EMAIL`, `ADMIN_PASSWORD` (first super admin), `OVAL_SMS_*`, `MAIL_*`.
Swagger UI: `http://localhost:8090/swagger-ui.html`.
The default port is 8090 because GeoServer already listens on 8080 on the development PC (override with `SERVER_PORT`).
If the machine has a global `SPRING_PROFILES_ACTIVE` environment variable (this PC has one for another project), it overrides
the `dev` default: start with `-Dspring-boot.run.profiles=dev` (as above) or `--spring.profiles.active=dev`, otherwise startup stops with
"JWT_SECRET must be set". Mail is only sent when `MAIL_ENABLED=true`, even if `SPRING_MAIL_*` variables exist.

Frontend (from `frontend/`):
```
npm install
npm start          # http://localhost:4200
npx ng build       # production build to dist/frontend
```
