# Port report: Trips + Customers (customer-module, trip-module)

## Endpoints
- GET /api/v1/customers (search, type, status, paging) — CustomerController@index
- GET /api/v1/customers/lookup (search, status) — trip forms
- GET /api/v1/customers/{id} (with ordersCount) — CustomerController@show
- POST /api/v1/customers — @store; PUT /api/v1/customers/{id} — @update; DELETE /api/v1/customers/{id} — @destroy
- GET /api/v1/orders (search, status, customerId, pickupFrom/To) — CustomerController@orders
- GET /api/v1/orders/active (CONFIRMED + IN_PROGRESS) — CustomerController@orderTracking
- GET /api/v1/orders/{id} — @showOrder; POST /api/v1/orders — @storeOrder; PUT /api/v1/orders/{id} — @updateOrder; DELETE /api/v1/orders/{id} — @destroyOrder
- GET /api/v1/trips (search, status, vehicleId, driverId, customerId, from/to) — TripController@index
- GET /api/v1/trips/active (IN_PROGRESS) — TripController@tracking
- GET /api/v1/trips/stats?customerId= — Customer total_trips/total_revenue accessors
- GET /api/v1/trips/{id} — @show; POST /api/v1/trips — @store (assignment SMS to driver + customer); PUT /api/v1/trips/{id} — @update (update SMS on IN_PROGRESS/CANCELLED, completion SMS on COMPLETED); DELETE /api/v1/trips/{id} — @destroy
- All endpoints carry @RequiredPermission (TRIPS_*, CUSTOMERS_*). Audit log on create/update/delete. SMS failures logged, never fail the request.

## Screens
- /trips — trips/index; /trips/new — trips/create; /trips/:id — trips/show; /trips/:id/edit — trips/edit
- /customers — customers/index (create/edit modal = customers/create, edit); /customers/:id — customers/show
- /customers/orders — customers/orders/index (delete only)

## Pending
- Order create/show/edit screens: PHP views customers/orders/{create,show,edit} do not exist (API done; no buttons shown).
- Trip tracking screen: trips/tracking.blade.php missing, no route (API GET /trips/active).
- Order tracking screen: customers/orders/tracking.blade.php missing, no route (API GET /orders/active).

## Differences from PHP
- PHP order validation used non-existent columns (description, quantity, unit_price, total_amount, order_date): mapped to cargoDescription, amount, pickupDate; quantity/unit_price dropped.
- PHP order statuses processing/shipped/delivered do not exist in the table; real ones used (PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED).
- Order number optional; auto ORD-yyyyMMdd-0001, unique.
- PHP route order bug: GET /customers/orders was registered after /customers/{id}, so the orders page never loaded; fixed.
- Trip edit: PHP appended "(Weight: X kg)" to notes each save and reset weight to 0; now a cargo_weight column.
- Trip SMS status text "In Progress" instead of "In_progress".
- Trip create rejects end before start on the same day. Overdue excludes cancelled trips.
- Customer revenue: PHP summed non-existent trip_cost; now sum of total_cost excluding cancelled trips.
- Customer show: PHP fields with no columns (credit limit, payment terms, tax id, company, state, region) dropped; city, postal code, country, status added.
- Customer email unique case-insensitive (409).
- Deletes blocked (409 DATA_IN_USE) when children exist, instead of MySQL cascades.
- Trip show: non-existent start_time/end_time replaced by departure/arrival.
- Vehicle/driver availability not enforced server-side (same as PHP).

## Entity / repository changes
- Trip: new column cargo_weight (10,2).
- New query methods in CustomerRepository, CustomerOrderRepository, TripRepository (+ TripStatusTotals projection).

## Build
- Backend compile customer-module,trip-module: OK. Frontend build: OK.

## Integrator notes
- Trip forms depend on /fleet/vehicles/lookup?status=AVAILABLE and /fleet/drivers/lookup?status=ACTIVE.
- Customer detail calls /trips?customerId= and /trips/stats?customerId=.
- /customers/lookup is CUSTOMERS_VIEW; other modules use it (consider when enforcing permissions).
- Local helpers features/trips/utils/trip-form.utils.ts (datetime-local) could be promoted to shared.
