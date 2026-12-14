# Port report: Workshop job cards + requisitions (workshop-module jobcard, requisition)

## Endpoints (base /api/v1/workshop)
- GET /job-cards (search, status, priority, vehicleId, assignedToId, paging) — JobCardController@index, @filterByStatus, @filterByVehicle
- GET /job-cards/lookup?openOnly= — job-card list used in RequisitionListController@create
- GET /job-cards/defaults?maintenanceRequestId= — JobCardController@create (prefill)
- GET /job-cards/{id} (with requisitions, item counts, action flags) — @show
- POST /job-cards (number JCyyyyMMdd####, status CREATED) — @store
- PUT /job-cards/{id} (CREATED or ON_HOLD only) — @update
- DELETE /job-cards/{id} (CREATED, no requisitions) — @destroy
- PATCH /job-cards/{id}/mark-in-progress, /mark-on-hold {reason}, /mark-completed — @markAsInProgress, @markAsOnHold, @markAsCompleted
- GET /requisitions (search, status, jobCardId) — RequisitionListController@index
- GET /requisitions/manager-queue, /head-queue — @managerQueue, @headQueue
- GET /requisitions/inventory-items — @create/@edit form data
- GET/POST/PUT/DELETE /requisitions[/{id}] — @show, @store, @update, @destroy
- PATCH /requisitions/{id}/submit, /approve-by-manager, /reject-by-manager, /approve-by-head, /reject-by-head, /complete {remarks} — matching methods
- @RequiredPermission on all (workshop.view/create/edit/delete/approve); audit on every write.

## Screens
- /workshop/job-cards — job-cards/index; /workshop/job-cards/new, /:id/edit — create/edit; /workshop/job-cards/:id — show (start, hold, complete, edit, delete, requisitions)
- /workshop/requisitions — index; /new, /:id/edit — create/edit (item rows FormArray); /:id — show (progress, approvals)
- /workshop/requisitions/manager-queue, /head-queue — manager-queue, head-queue

## Pending
- JobCardController@byVehicle: view workshop.job-cards.vehicle missing (covered by GET /job-cards?vehicleId=).
- JobCardController@export: "coming soon" placeholder in PHP; not ported.
- No PHP screen links "new job card from maintenance request" (API + ?maintenanceRequestId= route support it).

## Differences from PHP
- Index status/priority filters now work (PHP ignored them).
- Start allowed from ON_HOLD (resume); first startedAt kept.
- Start blocked only by DRAFT/SUBMITTED/PENDING requisitions (PHP required all approved, so completed/rejected blocked forever).
- On Hold only from CREATED/IN_PROGRESS; reason appended with a real newline.
- Completion notes appended, not replaced; completing completes open requisitions, rejected ones keep status.
- Editing a job card can change the vehicle (PHP validation dropped vehicle_id); optional estimated cost field added.
- Creating a requisition refused for completed/cancelled job cards (PHP checked only in the view).
- Unit optional on update too (falls back to inventory unit, then "pcs").
- Edit view rows without inventory link load as "new item" rows; "New item" mode added.
- Auto-created inventory items get a unique SKU AUTO-XXXXXXXX (PHP firstOrCreate never set the NOT NULL sku).
- Item statuses: reject -> REJECTED; complete -> APPROVED items FULFILLED.
- Blank remarks stored as null; reject defaults to "No remarks provided".
- Delete buttons for draft requisitions and deletable job cards (routes existed in PHP, no buttons).
- Money in TZS (PHP showed Rs./Tsh.).
- No role checks in PHP queues/approvals; none enforced here. No stock movement in this workflow (same as PHP).

## Entity / repository changes
- Entities unchanged. New query methods in JobCardRepository, RequisitionListRepository, RequisitionListItemRepository (EntityGraphs, number prefixes, grouped item counts).
- Helpers: util.jobcard.JobCardWorkflow, util.requisition.RequisitionWorkflow, serviceimpl.requisition.RequisitionItemBuilder.

## Build
- Backend compile workshop-module: OK. Frontend build: OK.

## Integrator notes
- Maintenance requests can link to /workshop/job-cards/new?maintenanceRequestId={id}.
- SKU generation could move to inventory module.
- Local status colours (manager_pending, on_hold…) could be added to shared/utils/status-colors.ts.
