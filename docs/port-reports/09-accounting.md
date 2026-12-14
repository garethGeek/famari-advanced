# Port report: Accounting (accounting-module)

## Endpoints (/api/v1/accounting; permissions identified)
- GET /dashboard — AccountingController@dashboard
- Accounts: GET /accounts, /accounts/summary — @chartOfAccounts; GET /accounts/lookup — @createAccount parent list; POST /accounts — @storeAccount; GET/PUT/DELETE /accounts/{id} — PHP routes exist, methods missing; ported by intent
- Journal entries: GET /journal-entries — @journalEntries; GET /stats; POST — @storeJournalEntry; POST /{id}/post — @postJournalEntry; POST /{id}/reverse — new; GET/DELETE /{id} — routes existed, methods missing
- Reports: GET /reports/trial-balance — @trialBalance; /balance-sheet — @balanceSheet; /income-statement — @incomeStatement; /cash-flow — @cashFlow; /aged-receivables — @agingReport
- Receivables: GET /receivables/invoices, /summary — @accountsReceivable; POST /receivables/invoices — @storeInvoice; GET /receivables/invoices/{id}; POST /receivables/payments — @storePayment; GET /receivables/payments, /{id}
- Payables: GET /payables/bills, /summary — @accountsPayable; POST /payables/bills — @storeBill; GET /payables/bills/{id}; POST /payables/payments — @storeSupplierPayment; GET /payables/payments, /{id}
- Bank & cash: GET /bank-accounts — @bankAccounts; GET /bank-accounts/overview — @bankCashManagement; GET /lookup; GET/POST/PUT/DELETE /bank-accounts/{id}; POST /{id}/set-default; GET /bank-transactions, /{id} — @bankTransactions; POST /bank-transactions — @storeBankTransaction; GET /reconciliations — @bankReconciliation; GET /{id}, POST, POST /{id}/complete, DELETE
- Fixed assets: GET /fixed-assets, /summary, /categories — @fixedAssets; GET /{id} — @showFixedAsset; POST — @storeFixedAsset; PUT /{id} — @updateFixedAsset; DELETE /{id} — @destroyFixedAsset; GET /fixed-assets/depreciations — @assetDepreciation; POST /fixed-assets/depreciation/calculate — @calculateDepreciation
- Budgets: GET /budgets, /summary — @budgetingManagement; GET /{id} — @showBudget; POST — @storeBudget; PUT /{id} — @updateBudget; DELETE /{id} — @destroyBudget; GET /budgets/variance-analysis — @varianceAnalysis
- Taxes: GET /taxes — @taxConfigurations; GET /taxes/transactions — @taxTransactions; GET /lookup; GET /{id}/calculate?amount=; GET/POST/PUT/DELETE /taxes/{id}
- Currencies: GET /currencies — @currencyManagement; GET /lookup; GET/POST/PUT/DELETE /{id}; GET /exchange-rates — @exchangeRates; POST /exchange-rates — @updateExchangeRates; GET /exchange-rates/latest; DELETE /exchange-rates/{id}

## Screens (/accounting)
- '' — accounting/dashboard
- chart-of-accounts — index (create/edit modal)
- journal-entries — index (post, delete, reverse with reason); journal-entries/new — create (FormArray, live totals, balance check)
- receivables — accounts-receivable/index
- payables — accounts-payable/index (quick payment entry, payment summary)
- bank-cash — bank-cash/index (account filter, running balance, inflow/outflow)
- fixed-assets — fixed-assets/index
- budgets — budgeting/index
- reports -> reports/trial-balance (filters, print, CSV)
- taxes, currencies — placeholders (no PHP views)

## Pending (API only, no PHP view)
- Account detail; journal entry detail
- AR aging report, invoice form, payment form
- AP bill form, payment form; row actions View/Edit/Send Reminder/Mark as Paid
- Bank reconciliation, new bank transaction, bank account forms
- Fixed asset create/edit/show and depreciation screens
- Budget create/edit/show and variance analysis
- Tax, currency, exchange-rate screens
- Balance sheet, income statement, cash flow screens
## Not ported
- General ledger (@generalLedger has no logic in PHP); payroll actions (HR scope); @auditTrail/@auditLog (common AuditTrail covers it); @reportsIndex and create* actions (lookups replace them); PHP Excel/PDF export (CSV + print instead)

## Differences from PHP
- Journal store: PHP validated entry_date (form sends transaction_date) and wrote non-existent total_amount/chart_of_account_id; port requires >= 2 lines, one side per line, debits = credits, active accounts; numbers from last number (not count+1).
- Posting DRAFT only under row lock; balances by normal balance; posted entries reversed (not edited/deleted); system entries not reversible by hand.
- Trial balance: PHP used is_posted/entry_date and a non-existent view path; rebuilt from opening + posted lines as of date; balance check adds net income.
- Dashboard: PHP recent activity was mock data -> real; profit margin month vs month (PHP mixed monthly revenue with all-time expenses); cancelled excluded.
- Cash flow: PHP filtered non-existent subtype 'cash'; uses ledger accounts linked to bank accounts. Income statement and balance sheet aggregate in JPQL (PHP had none).
- AR days overdue fixed (PHP computed backwards). AP "This Month Paid" (2,450,000) and "Due This Week" (1,250,000 / 5) were hard-coded in PHP; now computed. AP quick payment adds required payment method, bank account, reference.
- Bills: PHP never set bill_number/totals/line_items; port generates BILL-YYYY-NNNNNN, takes lines, computes totals. Payments get CP-/SP- numbers. Overpayment rejected; PAID/CANCELLED reject payments; paid/outstanding amounts updated (PHP bill status check never worked).
- AR/AP payments still not posted to the ledger (same as PHP).
- Bank transactions update the bank balance (PHP did not); optional contra account posts a journal entry; monthly inflow/outflow computed (never passed in PHP); reconciliation logic new (complete only when difference is zero).
- Fixed assets: PHP calculateDepreciation() did not exist; monthly depreciation in date order, never below salvage, posts Dr expense / Cr accumulated depreciation.
- Budgets: non-existent total_budgeted_amount -> totalAmount; actuals from posted lines (PHP getBalanceForPeriod did not exist); duplicate accounts rejected.
- Chart of accounts: subtype checked against type; parent same type; system accounts protected; in-use accounts not deletable; opening balance change shifts current balance.
- Exchange rates: PHP wrote non-existent `rate`; one row per currency per date (buy, sell, average); single base currency.
- Seeder: 64 accounts with zero balances (PHP sample balances did not balance), TZS (base), USD, EUR.

## Entity / repository changes
- ExchangeRate: + currency_id, rate_date, buy_rate, sell_rate, average_rate, is_active (+ index) — MySQL table had no columns.
- Budget: + budget_period. TaxConfiguration.tax_rate widened (5,4) -> (7,4) (18% did not fit). SupplierBillStatus: + PARTIAL.
- Invoice entities: no renames/removals.
- Repositories: row locks, entity graphs, aggregates, atomic addToBalance, running-balance window query, 8 projections.

## Build
- Backend compile accounting-module: OK. Frontend build: OK.

## Integrator notes
- Taxes/currencies menu entries point to placeholders (APIs ready).
- Existing tax_configurations with numeric(5,4) needs a manual ALTER (ddl update does not change precision).
- AccountingDataSeeder @Order(10).
