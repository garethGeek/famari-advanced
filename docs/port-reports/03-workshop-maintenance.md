# Port report: Workshop maintenance (workshop-module maintenance, schedule, request, sparepart, purchaseorder)

## Endpoints (/api/v1; 37, permissions identified)
- Maintenance records: GET /workshop/maintenance-records (search, vehicleId, type, from, to) — WorkshopController@maintenance; GET /stats; GET /upcoming — @schedules $upcomingMaintenance; GET /{id} — showMaintenance/editMaintenance; POST — storeMaintenance; PUT /{id} — updateMaintenance; DELETE /{id} — destroyMaintenance
- Schedules: GET /workshop/schedules (search, vehicleId, status, priority) — @schedules; POST — storeSchedule (next service date); GET/PUT/DELETE /{id} — new (PHP buttons were dead '#' links)
- Maintenance requests: GET /workshop/maintenance-requests (filters, priority order) — MaintenanceWorkflowController@index; GET /stats; GET /lookup; GET /technicians; GET /{id} (part requests + POs) — @show; POST — @store; POST /{id}/assign-technician (SMS) — @assignTechnician; POST /{id}/diagnosis — @updateDiagnosis; POST /{id}/request-parts — @requestParts; POST /{id}/complete (SMS) — @completeWork
- Part requests: POST /workshop/part-requests/{id}/approve (stock or shortage PO; SMS) — @approveParts; POST /{id}/reject — @rejectParts
- Spare parts: GET /workshop/spare-parts (search, category, stockStatus, status, inStock) — @partsIndex; GET /stats; GET /lookup; GET /{id} — new; POST — @storePart; PUT /{id} — new (PHP referenced a missing edit modal); POST /{id}/adjust-stock — new (PHP "Update Stock" modal posted to '#')
- Purchase orders: GET /workshop/purchase-orders (search, status, maintenanceRequestId) — @purchaseOrdersIndex; GET /{id} — @purchaseOrderShow; POST /{id}/approve, /cancel, /order, /receive — matching methods

## Screens
- /workshop -> redirects to /workshop/maintenance (PHP "Workshop Home" was the maintenance index)
- /workshop/maintenance, /new, /:id/edit, /:id — maintenance index/create/edit/show (show lists the vehicle's other records)
- /workshop/schedules, /new, /:id/edit — schedules index/create (+ new edit with status)
- /workshop/requests, /new, /:id — requests index/create/show (assign, diagnosis, parts approve/reject, request-parts modal, complete, POs, timeline)
- /workshop/spare-parts, /new, /:id/edit — parts index/create (+ new edit; stock via Update Stock)
- /workshop/purchase-orders, /:id — purchase-orders index/show

## Pending (PHP has no actions)
- Delete a spare part; create/edit a PO by hand (POs auto-created on shortage); edit/cancel a maintenance request; view a single schedule.
- Spare-part stock adjustments recorded through AuditTrail only (no stock-movement table for spare parts).

## Differences from PHP
- Fixed PHP column bugs: diagnosis -> initial_diagnosis; completion_notes/final_cost/completion_date -> final_report/actual_cost/completed_date; assigned_technician_id -> assigned_to; minimum_stock_level -> minimum_stock; quantity_in_stock -> stock_quantity; PO requestedBy -> createdByEmployee; issue_description -> description.
- Part-request statuses: 'pending' -> REQUESTED, 'pending_purchase' -> ORDERED.
- PO created_by was hard-coded 1; now the logged-in user's employee (matched by email) or null ("System").
- Diagnosis card tied to non-existent 'assigned' status; now INSPECTING/PARTS_REQUESTED/APPROVED/IN_PROGRESS. Complete from IN_PROGRESS or APPROVED.
- Completion SMS query lost its phone filter (OR precedence); fixed, active employees only.
- sendPartsShortageAlert was never called in PHP; now sent to supervisors on shortage PO or stock at/below minimum.
- PO receive allocates only ORDERED lines of that request as stock allows; request PARTS_REQUESTED -> APPROVED + technician SMS. PO cancel returns waiting lines to REQUESTED.
- Pessimistic lock on stock; never below zero (INSUFFICIENT_STOCK).
- Stats over all rows (PHP: current page only). Explicit priority ranking (PHP relied on MySQL ENUM order).
- Wrong-status PO action 422 INVALID_STATE; duplicate part number 409; technician must be active; completion date not in the future; request-parts lists ACTIVE in-stock parts with over-stock warning.
- Failed SMS never fails the request; message reports what happened.

## Entity / repository changes
- MaintenanceRequest: + actual_hours.
- PurchaseOrder: + maintenance_request_id (FK, indexed), approved_by, approved_at; created_by nullable.
- SparePart: + unit, warranty_period, is_critical.
- EntityGraph list/detail queries; SparePart findByIdForUpdate (PESSIMISTIC_WRITE); count/sum queries; PO number PO-yyyyMM-0001.

## Build
- Backend compile workshop-module: OK. Frontend build: OK.

## Integrator notes
- Production (ddl validate) needs DDL for the new columns above.
- MySQL data migration: enum values upper-case; part-request 'pending' -> REQUESTED, 'pending_purchase' -> ORDERED.
- Current employee, PO createdBy, part approvedBy rely on employees.email = users.email.
- Technician rule: active employees in department "maintenance" or position containing technician/mechanic. SMS supervisors: active employees with phone in department "fleet" or position containing manager/supervisor. Tune to real HR data.
- Menu "Workshop Home" /workshop redirects to /workshop/maintenance.
