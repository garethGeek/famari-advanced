import { Routes } from '@angular/router';

const income = () => import('./income/income-form.component').then((m) => m.IncomeFormComponent);
const expense = () => import('./expenses/expense-form.component').then((m) => m.ExpenseFormComponent);
const revenue = () => import('./revenue/revenue-form.component').then((m) => m.RevenueFormComponent);
const invoice = () => import('./invoices/invoice-form.component').then((m) => m.InvoiceFormComponent);
const cashReceipt = () => import('./cash-receipts/cash-receipt-form.component').then((m) => m.CashReceiptFormComponent);

export const FINANCE_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'income' },

  { path: 'income', title: 'Income', loadComponent: () => import('./income/income-list.component').then((m) => m.IncomeListComponent) },
  { path: 'income/new', title: 'Add Income', loadComponent: income },
  { path: 'income/:id', title: 'Income Details', loadComponent: () => import('./income/income-detail.component').then((m) => m.IncomeDetailComponent) },
  { path: 'income/:id/edit', title: 'Edit Income', loadComponent: income },

  { path: 'expenses', title: 'Expenses', loadComponent: () => import('./expenses/expense-list.component').then((m) => m.ExpenseListComponent) },
  { path: 'expenses/new', title: 'Add Expense', loadComponent: expense },
  { path: 'expenses/:id', title: 'Expense Details', loadComponent: () => import('./expenses/expense-detail.component').then((m) => m.ExpenseDetailComponent) },
  { path: 'expenses/:id/edit', title: 'Edit Expense', loadComponent: expense },

  { path: 'revenue', title: 'Revenue', loadComponent: () => import('./revenue/revenue-list.component').then((m) => m.RevenueListComponent) },
  { path: 'revenue/new', title: 'Record Revenue', loadComponent: revenue },
  { path: 'revenue/:id', title: 'Revenue Details', loadComponent: () => import('./revenue/revenue-detail.component').then((m) => m.RevenueDetailComponent) },
  { path: 'revenue/:id/edit', title: 'Edit Revenue', loadComponent: revenue },

  { path: 'invoices', title: 'Invoices', loadComponent: () => import('./invoices/invoice-list.component').then((m) => m.InvoiceListComponent) },
  { path: 'invoices/new', title: 'Create Invoice', loadComponent: invoice },
  { path: 'invoices/:id', title: 'Invoice Details', loadComponent: () => import('./invoices/invoice-detail.component').then((m) => m.InvoiceDetailComponent) },
  { path: 'invoices/:id/edit', title: 'Edit Invoice', loadComponent: invoice },
  { path: 'invoices/:id/payment', title: 'Record Invoice Payment', loadComponent: () => import('./invoices/invoice-payment.component').then((m) => m.InvoicePaymentComponent) },
  { path: 'invoices/:id/print', title: 'Print Invoice', loadComponent: () => import('./invoices/invoice-print.component').then((m) => m.InvoicePrintComponent) },
  { path: 'invoices/:id/print-compact', title: 'Print Invoice (Compact)', loadComponent: () => import('./invoices/invoice-print-compact.component').then((m) => m.InvoicePrintCompactComponent) },

  { path: 'cash-receipts', title: 'Cash Receipts', loadComponent: () => import('./cash-receipts/cash-receipt-list.component').then((m) => m.CashReceiptListComponent) },
  { path: 'cash-receipts/new', title: 'New Cash Receipt', loadComponent: cashReceipt },
  { path: 'cash-receipts/:id', title: 'Cash Receipt', loadComponent: () => import('./cash-receipts/cash-receipt-detail.component').then((m) => m.CashReceiptDetailComponent) },
  { path: 'cash-receipts/:id/edit', title: 'Edit Cash Receipt', loadComponent: cashReceipt },
];
