# Port report: Inventory + Settings + Documentation (inventory-module; settings & docs UI)

## Endpoints (/api/v1; permissions identified)
- GET /inventory/items (search, category, status, stockLevel, supplierId) — InventoryController@items; GET /lookup (code = SKU); GET /stats; GET /categories — @createItem/@editItem; GET /{id} — @showItem; POST — @storeItem; PUT /{id} — @updateItem; DELETE /{id} — @destroyItem
- GET /inventory/suppliers — @suppliers; GET /lookup (code = tax no.); GET /{id} — @showSupplier; POST — @storeSupplier; PUT /{id} — @updateSupplier; DELETE /{id} — @destroySupplier
- GET /inventory/movements (search, itemId, type, date range) — @movements; GET /{id}; POST (INVENTORY_ADJUST) — @storeMovement
- SMS settings API already in notification-module (/settings/sms); only the UI built here.

## Screens
- /inventory/items, /new, /:id/edit, /:id — items index/create/edit/show
- /inventory/suppliers, /new, /:id/edit, /:id — suppliers index/create/edit/show
- /inventory/movements, /new — movements index/create (detail as modal)
- /settings — settings/index; /settings/general (read-only); /settings/users (read-only); /settings/integrations; /settings/sms (API, notifications, templates, test)
- /documentation, /documentation/:section (14 sections, rewritten for the new system)

## Pending
- InventoryController@stock: no route, no view.
- SettingsController@update does nothing in PHP: general/user settings read-only, no save endpoint.
- Movement show: no PHP view (modal instead); movements not editable/deletable (no PHP action; correct with adjustments).
- Integrations: ZKTeco counts need HR endpoint (card links to /hr/zkteco); payment/accounting integrations informational only (no PHP logic).
- PHP "Test Balance (Debug)" route skipped.
- No parts-shortage SMS on low stock (inventory-module cannot call notification-module).

## Differences from PHP
- PHP inventory/settings actions were mostly stubs; full CRUD, validation and stock rules implemented from what the views intend.
- Supplier show/edit/update/delete routes added (PHP views existed, routes did not).
- TZS instead of "Rs."; overstock check skipped when no maximum set.
- Opening stock recorded as a movement; quantity edits recorded as adjustments; row lock; stock never below zero (6011); future-dated movements refused.
- Item delete also deletes its movements; supplier delete refused while items linked.
- Item status stored lower-case (active/inactive/discontinued); duplicate SKU 409.
- SMS UI never shows stored password/token (blank keeps them); token field added; test templates FAMARI.
- Settings home extra "User Settings" card. Documentation rewritten for the new system.

## Entity / repository changes
- InventoryItem: + maximumStockLevel, + supplier (supplier_id FK, indexed).
- StockMovement: + movementDate (indexed).
- Repository additions (fetch joins, row lock, SKU checks, stats, categories, per-supplier counts); InventoryItemSpecifications; enums InventoryItemStatus, StockLevel; StockLedger component (all stock changes, audited).

## Build
- Backend compile inventory-module: OK. Frontend build: OK.

## Integrator notes
- Items lookup accepts INVENTORY_VIEW or WORKSHOP_VIEW; suppliers lookup INVENTORY_VIEW or ACCOUNTING_VIEW.
- Supplier delete: PHP schema cascaded supplier_payments; with Hibernate keys delete is refused (409). Recommend bills/payments check from accounting.
- requisition_list_items.inventory_item_id: deleting an item used on a requisition returns 409.
- SMS backend issues found: delivery-status URL baseUrl + "status" without separator; test/balance return 200 with status=false on gateway failure; test endpoint does not validate phone.
- Promote blankToNull/todayIso (features/inventory/shared/inventory-labels.ts).
