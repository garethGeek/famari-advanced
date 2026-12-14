# Famari Advanced: final report of the PHP to Spring Boot + Angular port

Date: 2026-12-09. Source: the Laravel project `D:\ndondo\famari`. Target: `D:\ndondo\famari-advanced`.

Port rules used throughout:
- Every PHP action that has real logic became an API endpoint.
- An Angular screen was built only where PHP has a view. Where the view is missing, the API exists and the screen is listed as pending.
- The code ports what the PHP code meant to do, not its bugs. Every difference is written down.
- Permissions are identified on every endpoint but not enforced, as you asked.

Per-module detail (each endpoint with its PHP source, each screen, each difference) is in `docs/port-reports/01` to `10`.

---

## 1. Status at a glance

| Item | Result |
|---|---|
| Backend build | Spring Boot 3.5.6, Java 21, 15 Maven modules, 835 Java files. `mvn install` passes. |
| API | 359 operations on 249 paths in 61 controllers. No duplicate mappings. Swagger UI at `/swagger-ui.html`. |
| Frontend build | Angular 22, 171 components. Development and production builds pass with no errors or warnings. |
| Database | PostgreSQL. Hibernate created all 61 tables with no errors. Every PHP business table exists; Laravel framework tables were dropped (section 6). |
| Run test | Run against a real PostgreSQL 17 server (temporary copy, see section 3): app starts, seeders run, end-to-end API test passes. |
| Permissions | 63 permissions and 7 roles identified and seeded. Not enforced, as requested. |
| Automated tests | None written (no `src/test`). Verification was done by the run test in section 3. |

---

## 2. What was built

### Backend (`backend/`)
Module dependency order: `common → uaa → notification → hr → customer → inventory → fleet → trip / fuel / tracking → workshop → accounting → finance → dashboard → app`.

Each module is a system function with the same folder layout:
`controller` (API presentation) · `dto` (requests and responses) · `entity` · `enums` · `repository` · `mapper` · `service` (interfaces) · `serviceimpl` · `util`/`constants` where needed. Each of these is split into one sub-folder per feature.

- **common-module** (shared by every module):
  - `BaseEntity` with `createdBy`, `createdAt`, `updatedBy` and `updatedAt`, filled automatically by JPA auditing.
  - Constants and response codes 6000–6016.
  - `Response<T>`, `ListResponse<T>`, `PageResponse<T>` and `ErrorResponse`.
  - The global exception handler, which turns every error into the right HTTP status and code.
  - Utilities: dates, money, phone numbers, paging, strings, tokens.
  - The audit trail, `@RequiredPermission` and the permission codes.
- **GET responses:** every GET returns DTOs (or projections), never entities, so there is no recursion or lazy-loading leak. `open-in-view` is off.
- **uaa-module (users and security):**
  - Stateless JWT access tokens plus refresh tokens. Tokens are revoked by a token version, so logout and a password change end every session.
  - Login lockout: 5 failed attempts lock the account for 15 minutes.
  - BCrypt passwords; email verification; forgot and reset password; confirm password.
  - Profile: update details, change password, delete own account.
  - Admin: create and edit users, enable, disable and unlock them, assign roles. Roles come with a permission matrix.
  - Audit log viewer.
  - **Added in this final pass:** a user who must change the password (first login, or created by an admin) is now blocked by the API with code 6016 until they change it. Before, only the Angular screen enforced this.
- **notification-module:**
  - SMS (Oval gateway): send, bulk send, balance, delivery status. Settings, notification switches and templates are stored in the database. PHP had the credentials hard-coded.
  - Mail service, off by default (`MAIL_ENABLED=true` turns it on).
- **Business modules:** hr (with ZKTeco), customer (with orders), inventory, fleet, trip, fuel, tracking, workshop, accounting, finance and dashboard. See section 4.
- **Seed data, inserted on first start:**
  - the 7 roles and 63 permissions;
  - the chart of accounts (64 accounts with zero balances);
  - the currencies TZS (base), USD and EUR;
  - the first super admin, from `ADMIN_EMAIL` and `ADMIN_PASSWORD`. That account must change its password at first login.

### Frontend (`frontend/`)
- Angular 22 standalone components with signals; Bootstrap 5, Bootstrap Icons, Leaflet maps (OpenStreetMap tiles) and Chart.js charts.
- **App shell:** collapsible sidebar that mirrors the PHP menu, top bar, toasts, confirm dialogs, page titles.
- **Auth plumbing:**
  - route guards for signed-in, guest, verified email, forced password change and admin role;
  - an interceptor that adds the token and refreshes it automatically once on a 401.
- **Shared parts:** paged lists with search, sort and filters; pagination; status badges; a field-error component; a modal; the map component; a chart component; pipes for money and humanized labels.
- **Screens:**
  - **Auth:** login, register, forgot password, reset password, verify email.
  - **Profile.**
  - **Admin:** users, roles with the permission matrix, audit logs.
  - **Every business module,** as listed in section 4.

### Docs (`docs/`)
- `CONVENTIONS.md`: how the code is organized, how to build and run it, environment variables.
- `PERMISSIONS.md`: roles and the permission matrix.
- `ENTITY_MAP.md`: PHP table to Java entity mapping.
- `port-reports/01–10`: the per-module detail.
- `database/schema-postgresql.sql`: the full schema, for production.

---

## 3. How it was verified, and what was not

**Done:**
1. **Builds:** full backend build, plus frontend development and production builds. All passed.
2. **Startup checks:**
   - Searched all controllers for two endpoints claiming the same URL; none found.
   - Searched for duplicate bean, entity and table names; none found.
   - Checked every in-app link against the routes; all resolve.
3. **Database run:** started a temporary PostgreSQL 17 server in a scratch folder, on another port. Your own PostgreSQL and its data were not touched. Ran the backend against it:
   - All 61 tables were created with no DDL errors.
   - The seeders ran: 7 roles, 63 permissions, 64 accounts, 3 currencies, the admin user.
4. **End-to-end API test,** with payloads generated from the API's own schema:
   - **Create:** records in every module, including customers, vehicles, drivers, trips and orders; fuel; inventory; tracking devices, sensors and GPS points; workshop requests, records, schedules, job cards and requisitions; accounting journals, bank, AR/AP, fixed assets, budgets, taxes and currencies; finance income, expenses, revenue, invoices and receipts; HR employees, attendance and payroll; users.
   - **Read:** every list and detail GET endpoint that had a record to read (178 calls) returned 200. Only one did not: tracking history, which correctly asks for a vehicle or device.
   - **Update:** 26 updates succeeded; 3 were rejected by validation of my test data.
   - **Delete:** 21 deletes succeeded; 10 were correctly refused because the record is in use.
   - **Server errors:** none (no HTTP 500) anywhere.
5. **Workflows checked:**
   - Workshop: an out-of-stock part request creates a purchase order, which goes through approve, order and receive.
   - Payroll: a run goes through preview, create and process, and generates payslips.
   - Accounting: journal post and reverse work, and after real postings the trial balance balances (debit = credit).
   - Dashboard: shows the monthly payroll after a run.
6. **In the browser:**
   - Login works, and the forced password change sends the user to the change-password page.
   - The dashboard shows real data.
   - The Leaflet live map draws the vehicle at the GPS position it reported.
   - Vehicles, maintenance, payroll, invoices, inventory items and the trial balance pages load with no console errors.

**Not verified:**
- **ZKTeco devices:** the real device protocol was written but not tested on a device. There is none on the network.
- **SMS gateway:** sending was not tested with real credentials. Without them it fails cleanly ("SMS gateway is not configured").
- **Email:** sending is off by default and was not tested.
- **GPS hardware:** a real GPS device or gateway posting to `/api/v1/tracking/gps-data` was not tested.
- **Screens:** not every screen and form was clicked through in the browser. Only the pages listed above were checked visually.
- **Your data:** your own PostgreSQL database (`famari_advanced` on port 5432) was not used, because its password was not available. No MySQL data was migrated.

---

## 4. Module by module

| Module | Done (API + screens) | Pending | Report |
|---|---|---|---|
| Fleet & fuel | Vehicles (with trailer), drivers, licence alerts, fuel records, fuel stations, vehicle trip/fuel/maintenance history | Fuel record and station show/edit screens (no PHP views; API done). PHP stubs left out: assignments, consumption, efficiency, and the vehicle "Schedule Maintenance" buttons. | 01 |
| Trips & customers | Trips (with SMS to the customer), customers, customer detail, orders list | Order create/show/edit screens, trip tracking screen, order tracking screen (no PHP views; API done) | 02 |
| Workshop: maintenance | Maintenance records, schedules, maintenance requests (assign technician, diagnosis, request parts, complete), spare parts with stock adjustment, part requests (approve/reject), purchase orders (approve, order, receive, cancel) | No PHP action exists for: deleting a spare part, manual PO create/edit, editing or cancelling a request, a single-schedule view | 03 |
| Workshop: job cards & requisitions | Job cards, requisitions with the manager and head approval queues | Job card export (a "coming soon" placeholder in PHP); the per-vehicle view (covered by a filter) | 04 |
| HR & ZKTeco | Employees, attendance (CSV export), payroll runs (preview, process, cancel), payslips (API), ZKTeco devices: real TCP protocol, sync attendance, push/import users, health, status | Payslip screen (no PHP view); payslip PDF and sending (never built in PHP); posting payroll to accounting; test on a real device | 05 |
| GPS tracking | Devices, fuel sensors with calibration, GPS ingest (public endpoint), live map, history, vehicle trips, tracking dashboard, reports | Fuel sensor show screen, trip edit (no PHP view/route); distance and efficiency reports (PHP returns empty); Excel export; raw TCP listeners for Teltonika/SinoTrack (devices or a gateway must POST JSON over HTTP) | 06 |
| Inventory, settings, documentation | Items (with min/max levels and supplier), suppliers, stock movements with ledger; Settings: general, integrations, SMS (API, notifications, templates, test, balance), users; Documentation (14 sections) | General settings are read-only (PHP save did nothing); the PHP stock page had no route or view; low-stock SMS | 07 |
| Finance | Income (payments, recurring), expenses, revenue (payments), invoices (line items, payments, print, compact print, save as PDF), cash receipts (printable) | Budget page ("coming soon" in PHP), invoice email ("coming soon"), cash receipt export (dead link in PHP), revenue "Generate Invoice" (dead link) | 08 |
| Accounting | Dashboard, chart of accounts, journal entries (post, reverse), receivables, payables (quick payment), bank & cash, fixed assets with depreciation, budgets, trial balance (CSV, print). API also covers balance sheet, income statement, cash flow, aged receivables, taxes, currencies, exchange rates, reconciliations | Screens with no PHP view (API ready): account/journal detail, AR/AP forms, reconciliation, bank transaction and bank account forms, fixed asset and budget forms, variance analysis, taxes, currencies, exchange rates, balance sheet, income statement, cash flow. General ledger (no logic in PHP) | 09 |
| Dashboard & reports | Main dashboard (all module cards, charts, GPS panel, recent activity, upcoming maintenance) | Reports pages fleet/financial/operational are placeholders (PHP has neither views nor logic) | 10 |
| Users & security (built first) | See section 2 | Permission enforcement (deferred, as you asked) | CONVENTIONS, PERMISSIONS |

---

## 5. PHP bugs fixed in the port (highlights)

Each port report lists them all; these are the ones with business impact.

**Finance**
- Invoice line totals were always saved as 0.
- Invoice payments ignored tax and discount, and no payment record was created.
- Revenue payments were written to columns that do not exist.
- The cash-receipt summary cards were always 0.
- Receipt numbers were random numbers generated in the browser.

**Accounting**
- Journal entries validated and saved columns that do not exist.
- The trial balance used a missing view and wrong columns.
- AR "days overdue" was computed backwards.
- AP "This Month Paid" and "Due This Week" were hard-coded numbers.
- Bills never got a number, totals or lines.
- Depreciation called a method that does not exist.
- Exchange rates were written to a column that does not exist.
- The seeded sample balances did not balance.

**HR**
- The ZKTeco protocol was simulated or broken.
- Attendance sync ignored the date range.
- "Clear attendance" deleted database rows using the wrong column.
- Payroll was a placeholder.

**Tracking, inventory, workshop, SMS**
- Various filters that were ignored, and status values that did not match the database enums.
- The SMS delivery-status URL was missing a separator.
- The SMS test endpoint accepted any text as a phone number.

---

## 6. Not done: the full list

**A. API ready, screen pending because PHP has no view** (no buttons link to them):
- Fuel record and fuel station show/edit.
- Order create/show/edit; trip tracking and order tracking.
- Fuel sensor show; tracking trip edit.
- Payslips.
- In accounting:
  - account and journal entry detail;
  - AR invoice and payment forms; AP bill and payment forms;
  - reconciliation, bank transaction and bank account forms;
  - fixed asset and budget create/edit/show, and variance analysis;
  - taxes, currencies and exchange rates;
  - balance sheet, income statement and cash flow.

**B. Never implemented in PHP (placeholders, "coming soon" or dead links), so there was nothing to port:**
- Finance: budget page, invoice email, cash receipt export, "Generate Invoice".
- Workshop: job card export.
- Reports: fleet/financial/operational report pages.
- Accounting: general ledger.
- Tracking: distance and efficiency reports; Excel exports (CSV and print are provided where PHP showed export buttons).
- HR: payslip PDF and sending.
- Fleet: vehicle "Schedule Maintenance" and "Maintenance History" alerts; assignments, consumption and efficiency pages.
- Settings: saving general settings (the PHP save did nothing).

**C. Deliberately not ported:**
- Laravel framework tables: cache, cache_locks, jobs, job_batches, failed_jobs, sessions, migrations, password_reset_tokens, personal_access_tokens. JWT and the `user_tokens` table replace the ones that mattered.
- PHP debug pages: the dashboard debug page and the SMS "Test Balance (Debug)" route.
- Raw TCP GPS listeners. GPS data comes in over HTTP.

**D. Still to do before production:**
1. **Permission enforcement:** the codes are on every endpoint and menu item, but nothing checks them, and the menu does not hide items by permission (only Admin is limited by role). This is the agreed next phase.
2. **GPS endpoint protection:** `/api/v1/tracking/gps-data` is public, as in PHP. Add a device key or a rate limit.
3. **Moving the MySQL data:** a migration script is needed. Enum values become upper-case; part requests map `pending → REQUESTED` and `pending_purchase → ORDERED`. New columns are listed in each port report.
4. **Payroll to accounting:** posting payroll to the ledger is not built. Neither is posting AR/AP payments to the ledger (PHP did not do it either).
5. **Low-stock SMS:** inventory cannot call the SMS module yet.
6. **Automated tests:** none exist.
7. **Database indexes:** suggested in report 10 (trips status/date, finance date columns, attendance date).

---

## 7. Decisions for you
- **Same person, two records:** several features link the logged-in user to an employee by matching email (`users.email` = `employees.email`): technician assignment, PO creator, part approver. Keep that rule, or add a user link on employees?
- **Tracking fuel cost currency:** it is USD 1.50/litre, as in PHP. Change it to TZS? (`TRACKING_FUEL_CURRENCY`, `TRACKING_DEFAULT_FUEL_PRICE`.)
- **Dashboard rules kept from PHP, which need a business review:**
  - Revenue adds the invoice and its payment, so the same money is counted twice.
  - Amounts in different currencies are added without conversion.
  - "Active vehicles" counts only vehicles with status AVAILABLE.
- **Invoice numbers:** finance numbers invoices `INV-202612…` and accounting `INV-2026-…`. Pick one format.
- **Printed company details:** the company address, phone and email on printed invoices are copied from PHP and fixed in the code. Move them to Settings?

---

## 8. How to run

These notes are specific to this PC.
- The backend port is **8090**, because GeoServer already uses 8080. The frontend development setup points to 8090.
- Windows has a global `SPRING_PROFILES_ACTIVE` variable set for another project. Start with the dev profile explicitly, or startup stops with "JWT_SECRET must be set".
- `SPRING_MAIL_*` variables exist too, but no mail is sent unless `MAIL_ENABLED=true`.

```powershell
# backend (from backend/)
$env:DB_PASSWORD = "<your postgres password>"   # database famari_advanced must exist
$env:ADMIN_PASSWORD = "<first admin password>"  # optional; if empty a random one is printed once in the log
mvn -q install -DskipTests                       # first time, and after changing a module other than app
mvn -pl app spring-boot:run "-Dspring-boot.run.profiles=dev"
```
```powershell
# frontend (from frontend/)
npm start        # http://localhost:4200
```
For production:
- Set `SPRING_PROFILES_ACTIVE=prod`, `JWT_SECRET` (32+ characters), `DB_*`, `CORS_ALLOWED_ORIGINS` and `OVAL_SMS_*`.
- Create the schema with `docs/database/schema-postgresql.sql`; prod validates the schema and does not create it.
- Build the frontend with `npx ng build`.
