# Port report: Dashboard + Reports (dashboard-module)

## Endpoints (all DASHBOARD_VIEW, not enforced)
- GET /api/v1/dashboard — DashboardController@index $stats (fleet, trips, finance + revenue breakdown today/month, maintenance, fuel, hr, customers, inventory, banking, tracking, hasData, generatedAt)
- GET /api/v1/dashboard/vehicle-activities — DashboardController::getVehicleActivities
- GET /api/v1/dashboard/recent-activities — DashboardController::getRecentActivities
- GET /api/v1/dashboard/upcoming-maintenance — DashboardController::getUpcomingMaintenance
- All figures via JPQL COUNT/SUM/GROUP BY in repository/dashboard (AggregateQuerySupport base); lists capped at 10 rows per source; read-only transactions.

## Screens
- /dashboard — dashboard.blade.php (welcome alert, KPI cards, finance/HR/distance/warehouse cards, insight meters, fleet activity, recent activities, system status, GPS panel + quick actions, upcoming maintenance). Widgets load in parallel with own loading/error/retry; chart deferred on viewport.

## Pending
- /reports/fleet, /reports/financial, /reports/operational: ReportController returns views that do not exist and has no logic — placeholders kept.
- DashboardController@debug: not ported (MySQL table debug page, queries non-existent trips.total_amount).
- Monthly payroll: integration fix after the HR port. It is now the gross pay of the payroll runs paid this month (cancelled runs excluded); PHP always showed 0.
- No dashboard map (PHP has none).

## Differences from PHP
- Wrong column names fixed (PHP silently returned 0): fuel liters; inventory quantity_in_stock/minimum_stock_level/unit_price; spare parts stock_quantity/minimum_stock/unit_cost (+ out-of-stock counted); bank balance fallback removed; income uses income.net_amount (PHP checked table 'incomes' -> always 0); VehicleTrip ONGOING instead of non-existent 'active'; attendance present = distinct employees today not ABSENT (no 'type' column).
- Removed "temporary" fallbacks (all trips when no completed; all drivers/employees when none active; non-existent total_amount for expenses).
- Maintenance due no longer hides vehicles without insurance date.
- Cancelled invoices, receipts, income, supplier bills excluded from revenue/expenses.
- Upcoming maintenance: days_until fixed (Carbon 3 negative decimals showed everything overdue); whole-day window today..+30; top 10 per source.
- Recent activities sorted by real timestamps (PHP sorted "x ago" strings); readable titles; request title instead of non-existent request_type.
- Kept as PHP, needs business review: active vehicles/utilization count only AVAILABLE; revenue adds trips + invoices + customer payments + cash receipts + income (invoice and its payment double-counted); no currency conversion (bank accounts/invoices default USD); period counts use created_at; device online = 30 min (model scope says 10).
- Added: vehicles-by-status bar; revenue-by-source chart + today/month table; stock meter shows 0 with no items (PHP showed 85%).

## Entity / repository changes
- None outside dashboard-module.

## Build
- Backend compile dashboard-module: OK. Frontend build: OK. JPQL names verified by hand against entity classes (javap).

## Integrator notes
- Quick-action links /tracking/devices/new, /tracking/fuel-sensors/new, /workshop/schedules depend on tracking/workshop routes.
- Promote candidates: dashboard widgets progress-meter, widget-error, utils timeAgo/levelColor; backend AggregateQuerySupport.
- Suggested PostgreSQL indexes: trips(status, created_at), date columns of expenses/income/invoices/payments/cash receipts/fuel records, attendances(attendance_date).
