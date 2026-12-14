# Port report: Fleet + Fuel (fleet-module, fuel-module)

## Endpoints (FLEET_* / FUEL_* permissions identified)
- Vehicles: GET /api/v1/fleet/vehicles (search, status, type, fuelType) — FleetController@vehicles; GET /lookup (status, type); GET /{id} (with statistics) — @showVehicle/@editVehicle; POST (optional trailer) — @storeVehicle; PUT /{id} — @updateVehicle; DELETE /{id} — @destroyVehicle
- Drivers: GET /api/v1/fleet/drivers (search, status, type EMPLOYEE/EXTERNAL, expiring) — @drivers; GET /stats; GET /lookup (status); GET /available-employees — @createDriver; GET /employees/{employeeId} — @getEmployeeDetails; GET /{id} (employee, trip count, last 5 trips) — @showDriver/@editDriver; POST — @storeDriver; PUT /{id} — @updateDriver; DELETE /{id} — @destroyDriver
- Alerts: GET /api/v1/fleet/alerts/license-expiry?days=30 — $expiringSoon + partial fleet/alerts/license_expiry
- Fuel records: GET /api/v1/fuel/records (search, vehicleId, driverId, fuelType, dateFrom, dateTo) — FuelController@records; GET /summary; GET /{id} — @showRecord; POST — @storeRecord; PUT /{id} — @updateRecord; DELETE /{id} — @destroyRecord
- Fuel stations: GET /api/v1/fuel/stations (search, active, brand, city) — @stations; GET /summary; GET /lookup; GET /{id} — @showStation; POST — @storeStation; PUT /{id} — @updateStation; DELETE /{id} — @destroyStation
- Lookup formats: vehicle "REG - Make Model" (code reg no.), driver "First Last" (code licence), station name (code city).

## Screens
- /fleet/vehicles, /new, /:id, /:id/edit — fleet/vehicles index/create/show/edit
- /fleet/drivers (stat cards, filters, licence-expiry banner), /new, /:id, /:id/edit — fleet/drivers index/create/show/edit
- /fuel/records, /fuel/records/new — fuel/records index/create
- /fuel/stations, /fuel/stations/new — fuel/stations index/create

## Pending
- Fuel record show/edit screens: PHP views fuel.records.show/edit missing (API done).
- Fuel station show/edit screens: no PHP views (API done; station cannot be deactivated from UI).
- FleetController@assignments, FuelController@consumption, @efficiency: missing views, no logic, no routes.
- Vehicle "Schedule Maintenance"/"Maintenance History" buttons were alert() stubs in PHP: left out.
- FuelStation::fuelRecords (name-matched) relation not used by any view: not exposed.

## Differences from PHP
- Vehicle edit: PHP edit view lacked required fuel type/status inputs (every update failed) and duplicated chassis input; fixed.
- Vehicle statistics were hard-coded 0 in PHP; now real counts.
- Deletes blocked (409) where MySQL cascaded (vehicle with trips/fuel records, driver with trips); driver delete nulls fuel_records.driver_id as PHP schema did.
- Case-insensitive uniqueness (409); trailer reg/chassis must differ from vehicle (PHP 500).
- Extra fields PHP validated but had no inputs: insurance policy no., external driver email, station lat/lng (map picker) + notes.
- Licence alert "View Details" filter fixed (PHP used ignored filter=expiring).
- Licence status EXPIRED (<= today) / EXPIRING_SOON (30 days); "after today" rule on update kept.
- Fuel total computed server-side (litres x price).
- PHP fallback listing employees as drivers not ported; non-existent 'retired' status exclusion dropped.
- Station stat cards over all active stations (PHP: current page only); TZS instead of "$".
- Capacity unit "tons" everywhere.
- Extra filters; unknown sort fields fall back to default; audit log on create/update/delete (PHP had none).

## Entity / repository changes
- No entity changes. New (non-stored) enums DriverType, LicenseStatus.
- Vehicle/Driver/FuelRecord/FuelStation repositories: uniqueness checks, entity graphs, stats, licence-expiry query.
- Native SQL in fleet repositories reads trips(driver_id, vehicle_id, origin, destination, status, departure_time, created_at), fuel_records(vehicle_id, driver_id, liters), maintenance_records(vehicle_id) (later modules in the dependency order).
- Helpers: fleet/util/SortGuard (also used by fuel), fleet/validation/@VehicleYear, FleetConstants, FuelConstants.

## Build
- Backend compile fleet-module,fuel-module: OK.
- Frontend: 0 errors in fleet/fuel; at that time 28 errors in features/documentation (other agent still writing).

## Integrator notes
- Promote SortGuard to common-module/util; fleet-form.utils.ts (todayIso, blankToNull, numberOrNull, expiryState) to shared/utils (fuel imports it from fleet).
- Delete target-fleet and dist-agents/fleet build output.
