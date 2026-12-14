import { Routes } from '@angular/router';
import { placeholder } from '../../shared/utils/placeholder-route';

/**
 * Accounting screens (PHP resources/views/accounting/*). Only PHP views that exist have screens;
 * taxes and currencies have API endpoints but no PHP views, so they stay placeholders.
 */
export const ACCOUNTING_ROUTES: Routes = [
  { path: '', title: 'Accounting', loadComponent: () => import('./dashboard/accounting-dashboard.component').then((m) => m.AccountingDashboardComponent) },
  { path: 'chart-of-accounts', title: 'Chart of Accounts', loadComponent: () => import('./chart-of-accounts/chart-of-accounts.component').then((m) => m.ChartOfAccountsComponent) },
  { path: 'journal-entries', title: 'Journal Entries', loadComponent: () => import('./journal-entries/journal-entry-list.component').then((m) => m.JournalEntryListComponent) },
  { path: 'journal-entries/new', title: 'Create Journal Entry', loadComponent: () => import('./journal-entries/journal-entry-form.component').then((m) => m.JournalEntryFormComponent) },
  { path: 'receivables', title: 'Accounts Receivable', loadComponent: () => import('./receivables/receivables.component').then((m) => m.ReceivablesComponent) },
  { path: 'payables', title: 'Accounts Payable', loadComponent: () => import('./payables/payables.component').then((m) => m.PayablesComponent) },
  { path: 'bank-cash', title: 'Bank & Cash', loadComponent: () => import('./bank-cash/bank-cash.component').then((m) => m.BankCashComponent) },
  { path: 'fixed-assets', title: 'Fixed Assets', loadComponent: () => import('./fixed-assets/fixed-asset-list.component').then((m) => m.FixedAssetListComponent) },
  { path: 'budgets', title: 'Budgeting', loadComponent: () => import('./budgets/budget-list.component').then((m) => m.BudgetListComponent) },
  placeholder('taxes', 'Taxes'),
  placeholder('currencies', 'Currencies'),
  { path: 'reports', pathMatch: 'full', redirectTo: 'reports/trial-balance' },
  { path: 'reports/trial-balance', title: 'Trial Balance', loadComponent: () => import('./reports/trial-balance.component').then((m) => m.TrialBalanceComponent) },
];
