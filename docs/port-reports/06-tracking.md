# Port report: GPS Tracking (tracking-module)

## Endpoints (/api/v1/tracking; permissions identified)
- GET /dashboard, /dashboard/vehicles — VehicleTrackingController@index
- GET /live?onlineOnly=&vehicleId= — @getLivePositions
- GET /devices (search, status, deviceType, vehicleId) — @devices; GET /devices/lookup; GET /devices/unassigned-vehicles — @createDevice/@devices; GET /devices/{id} — @editDevice; POST — @storeDevice; PUT /{id} — @updateDevice; DELETE /{id} — @destroyDevice
- POST /gps-data (PUBLIC, no JWT; device must exist and be ACTIVE) — @receiveGpsData
- GET /history (vehicleId|trackingDeviceId, from, to, validOnly, limit; default 24 h, max 7 days, capped points) — new
- GET /fuel-sensors, /{id}; POST; PUT /{id}; DELETE /{id} — @fuelSensors, @showFuelSensor/@editFuelSensor, @storeFuelSensor, @updateFuelSensor, @destroyFuelSensor
- GET /trips (vehicleId, driverId, startDate, endDate, status), /trips/summary, /trips/{id} (route capped); POST /trips; DELETE /trips/{id} — @trips, @showTrip, @storeTrip, @destroyTrip
- GET /reports/summary, /reports/fuel — @reports (summary, fuel)
- Scheduled TrackingDeviceStatusJob: marks quiet devices offline (60 s).

## Screens
- /tracking — tracking/index (stats, quick actions, vehicle status table, online devices; refresh 30 s)
- /tracking/live — tracking/live (Leaflet map + vehicle list, 30 s refresh toggle, follow vehicle, 24 h route, ?vehicle=)
- /tracking/devices — devices index/create/edit (modal; unassigned vehicles; setup guide; ?vehicle=, ?edit=, ?add=)
- /tracking/fuel-sensors — fuel-sensors index/create/edit (modal with calibration rows)
- /tracking/trips — trips index/create (filters, summary cards, record-trip modal, ?vehicleId=)
- /tracking/trips/:id — trips/show (route polyline map, stats, first 20 GPS points, print)
- /tracking/reports — reports index/summary/fuel (charts, tables)

## Pending
- Fuel sensor show screen: PHP view missing (API exists).
- Trip edit/update: PHP view missing and no update route.
- Distance and efficiency report types: PHP returns [] (no views).
- Excel export of reports: PHP ignores export param. DataTables export buttons not ported (print available).
- Automatic trip detection from GPS: not in PHP (trips recorded by hand, filled from GPS).
- Raw TCP Teltonika/SinoTrack listeners (ports 8080/8081 in PHP guide): not implemented; devices/gateway must POST JSON over HTTP.

## Differences from PHP
- Device vehicle optional (as the view says); device_id unique case-insensitive; one device per vehicle; non-existent imei/sim_number/installation_date fields dropped; configuration must be a JSON object; deleting a device deletes its GPS data and sensors and detaches trips.
- Online = last_communication within 10 minutes; offline job clears is_online (PHP never cleared it).
- GPS receive: rejects inactive devices, validates payload (camelCase or snake_case), rejects future gps_time, updates last position only on valid fix, updates fuel sensor levels (PHP model method was never wired), standard Response wrapper.
- Trips: queries gps_time (PHP used non-existent `timestamp`); statuses ONGOING/COMPLETED/INCOMPLETE only (PHP form offered planned/cancelled); origin/destination saved to start_address/end_address (PHP wrote non-existent columns); duration/efficiency computed; GPS fills coordinates/speeds/distance; driver is an HR employee; server-side paging.
- Reports: end date inclusive; correct month range; exact average speed; fuel report uses real sensor readings (PHP used rand()); per-fuel-type configurable prices (currency default USD; PHP flat 1.50 $); fuel type chart counts each vehicle once; no alert for sensors with no reading.
- Map links to OpenStreetMap instead of Google Maps.

## Entity / repository changes
- New enum FuelLevelStatus; no entity field changes.
- Repository additions (EntityGraphs, uniqueness, online count, markOfflineBefore, LATERAL latest-point query, track queries, deletes, report projections); VehicleTripRepositoryCustom/Impl (Criteria totals).
- Local helpers: GeoUtil, FuelLevelUtil, FlexibleDateTimeDeserializer, TrackingProperties; frontend TimeAgoPipe, tracking-utils.

## Build
- Backend compile tracking-module: OK. Frontend build: OK.

## Integrator notes
- Optional properties app.tracking.*: online-window-minutes (10), max-history-days (7), max-history-points, max-route-points, max-report-days (366), max-future-skew-minutes, offline-sweep-ms (60000), fuel-price-currency (USD), default-fuel-price, fuel-prices.PETROL/DIESEL/ELECTRIC/HYBRID.
- Recommended: device shared secret or rate limit on public POST /gps-data.
- Dashboard quick links /tracking/devices/new and /tracking/fuel-sensors/new must change to the ?add= query form.
