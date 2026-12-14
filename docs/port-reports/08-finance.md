# Port report: Finance (finance-module)

## Endpoints (/api/v1/finance; FINANCE_* identified)
- Income: GET /income (search, category, status, incomeType, customerId, isRecurring, dateFrom, dateTo) — FinanceController@income; GET /income/summary; GET /income/{id} — showIncome/editIncome; POST — storeIncome; PUT /{id} — updateIncome; DELETE /{id} — destroyIncome; POST /{id}/payment — recordIncomePayment; POST /{id}/next-occurrence — Income::createNextOccurrence
- Expenses: GET /expenses (search, category, vehicleId, paymentMethod, dates) — @expenses; GET /summary (+ per category); GET /{id}, POST, PUT /{id}, DELETE /{id} — show/edit/store/update/destroyExpense
- Revenue: GET /revenue (search, category, status, customerId, dates), GET /summary, GET /{id}, POST, PUT /{id}, DELETE /{id}; POST /{id}/payment — recordRevenuePayment
- Invoices (accounting CustomerInvoice tables): GET /invoices (search, status, customerId, dates), GET /summary, GET /{id} (lines + payments; also serves show/edit/payment form/print/print compact/PDF rendered client-side), POST, PUT /{id}, DELETE /{id}; POST /{id}/payment — recordInvoicePayment
- Cash receipts: GET /cash-receipts (search, paymentMethod, status, bankAccountId, dates), GET /summary, GET /{id}, POST, PUT /{id}, DELETE /{id} — CashReceiptController resource
- Lookups (new): GET /lookups/trips, GET /lookups/orders (default COMPLETED, includeId)

## Screens (/finance)
- income, income/new, income/:id/edit, income/:id (payment form, recurring panel)
- expenses, expenses/new, expenses/:id/edit, expenses/:id
- revenue (payment modal), revenue/new, revenue/:id/edit, revenue/:id
- invoices, invoices/new, invoices/:id/edit (line items, live totals), invoices/:id, invoices/:id/payment, invoices/:id/print (?pdf=1), invoices/:id/print-compact
- cash-receipts, cash-receipts/new, cash-receipts/:id/edit, cash-receipts/:id (printable receipt)
- /finance redirects to /finance/income

## Pending
- FinanceController::budget(): no route; view says "coming soon".
- Invoice email: "coming soon" in PHP.
- Cash-receipt export: pointed to a non-existent /export route.
- Revenue "Generate Invoice": dead '#' link in PHP.

## Differences from PHP
- Revenue payment wrote non-existent amount_paid/payment_date; now amount_received. Revenue update keeps trip/order/currency (PHP reset currency to TZS). Overdue = OVERDUE or PENDING > 30 days.
- Income index filters now work (PHP ignored them); update recalculates amount due/status; "Create Next Occurrence" works (was "coming soon").
- Invoices: line totals were saved to total_price and stayed 0 — now qty x price; subtotal computed server-side; total = subtotal + tax - discount (PHP payment/print ignored tax/discount); new invoices PENDING; numbers INV-yyyyMM####; payment creates customer_payments row PAY-yyyyMM-#### (PHP created none); PAID/PARTIAL status; overpayment and paying PAID/CANCELLED rejected; delete with payments blocked (409); overdue card fixed; "other" method dropped, credit_card -> CARD; PDF via browser print; non-existent company line dropped; trips shown "Trip #id - origin -> destination".
- Expenses: stats over all records, TZS instead of "$"; non-existent 'retired' filter dropped.
- Cash receipts: stat cards were never passed to the view (always 0) — now calculated; date filters work; receipt number generated on server RCP-yyyyMMdd-NNN (PHP random in browser), not editable.
- Orders lookup used non-existent 'delivered' status; now COMPLETED.
- Validation: due date >= income date; invoice due date > invoice date; recurring needs frequency; payment <= amount due.
- All writes audited (income.*, expense.*, revenue.*, invoice.*, cash_receipt.*).

## Entity / repository changes
- No entity changes. Repository additions for Income, Expense, Revenue, CashReceipt; new FinanceInvoiceQueryRepository (EntityManager) — accounting files untouched.
- CashReceiptNew.php is dead code in PHP (declares class CashReceipt; cannot be autoloaded).

## Build
- Backend compile finance-module: OK. Frontend build: OK.

## Integrator notes
- Consider moving /finance/lookups/trips and /orders into shared LookupService.
- Number formats differ from accounting (INV-2026-000001, CP-2026-…) — no collision, may unify.
- Beans named FinanceInvoice* to avoid clashes with accounting.
- Local helpers: finance-form.utils.ts, related-lookups.ts, finance/components, FinanceUtil, AuditDetails.
- Invoice company details hard-coded from PHP in finance/utils/company-info.ts (replace with settings later).
