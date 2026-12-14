/** DTOs of the accounting API (/api/v1/accounting/...). Money values arrive as numbers. */

export type AccountType = 'ASSET' | 'LIABILITY' | 'EQUITY' | 'REVENUE' | 'EXPENSE';
export type AccountSubtype =
  | 'CURRENT_ASSET' | 'FIXED_ASSET' | 'CURRENT_LIABILITY' | 'LONG_TERM_LIABILITY' | 'EQUITY'
  | 'OPERATING_REVENUE' | 'OTHER_REVENUE' | 'OPERATING_EXPENSE' | 'OTHER_EXPENSE' | 'COST_OF_GOODS_SOLD';
export type JournalStatus = 'DRAFT' | 'POSTED' | 'REVERSED';

export interface Option<T extends string = string> {
  value: T;
  label: string;
}

export const ACCOUNT_TYPES: Option<AccountType>[] = [
  { value: 'ASSET', label: 'Assets' },
  { value: 'LIABILITY', label: 'Liabilities' },
  { value: 'EQUITY', label: 'Equity' },
  { value: 'REVENUE', label: 'Revenue' },
  { value: 'EXPENSE', label: 'Expenses' },
];

/** Subtypes allowed for each account type (same rule as the API). */
export const ACCOUNT_SUBTYPES: Record<AccountType, Option<AccountSubtype>[]> = {
  ASSET: [
    { value: 'CURRENT_ASSET', label: 'Current Asset' },
    { value: 'FIXED_ASSET', label: 'Fixed Asset' },
  ],
  LIABILITY: [
    { value: 'CURRENT_LIABILITY', label: 'Current Liability' },
    { value: 'LONG_TERM_LIABILITY', label: 'Long-term Liability' },
  ],
  EQUITY: [{ value: 'EQUITY', label: 'Equity' }],
  REVENUE: [
    { value: 'OPERATING_REVENUE', label: 'Operating Revenue' },
    { value: 'OTHER_REVENUE', label: 'Other Revenue' },
  ],
  EXPENSE: [
    { value: 'OPERATING_EXPENSE', label: 'Operating Expense' },
    { value: 'OTHER_EXPENSE', label: 'Other Expense' },
    { value: 'COST_OF_GOODS_SOLD', label: 'Cost of Goods Sold' },
  ],
};

/** Badge colour per account type (PHP account_type_color / trial balance badges). */
export const ACCOUNT_TYPE_COLORS: Record<AccountType, string> = {
  ASSET: 'primary',
  LIABILITY: 'warning',
  EQUITY: 'info',
  REVENUE: 'success',
  EXPENSE: 'danger',
};

export const JOURNAL_REFERENCE_TYPES: Option[] = [
  { value: 'manual', label: 'Manual Entry' },
  { value: 'invoice', label: 'Invoice' },
  { value: 'payment', label: 'Payment' },
  { value: 'expense', label: 'Expense' },
  { value: 'adjustment', label: 'Adjustment' },
];

export const SUPPLIER_PAYMENT_METHODS: Option[] = [
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
  { value: 'CASH', label: 'Cash' },
  { value: 'CHEQUE', label: 'Cheque' },
  { value: 'CARD', label: 'Card' },
];

export function optionLabel(options: Option[], value: string | null | undefined): string {
  return options.find((o) => o.value === value)?.label ?? value ?? '';
}

// ------------------------------------------------------------------ chart of accounts

export interface ChartOfAccount {
  id: number;
  accountCode: string;
  accountName: string;
  fullAccountName: string;
  accountType: AccountType;
  accountSubtype: AccountSubtype | null;
  parentAccountId: number | null;
  parentAccountCode: string | null;
  parentAccountName: string | null;
  description: string | null;
  openingBalance: number;
  currentBalance: number;
  isActive: boolean;
  isSystemAccount: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ChartOfAccountRequest {
  accountCode: string;
  accountName: string;
  accountType: AccountType;
  accountSubtype: AccountSubtype | null;
  parentAccountId: number | null;
  description: string | null;
  openingBalance: number | null;
  isActive: boolean;
}

export interface ChartOfAccountSummary {
  totalAssets: number;
  totalLiabilities: number;
  totalEquity: number;
  totalRevenue: number;
  totalExpenses: number;
  totalAccounts: number;
}

// ------------------------------------------------------------------ journal entries

export interface JournalLine {
  id: number;
  accountId: number;
  accountCode: string;
  accountName: string;
  accountType: AccountType;
  description: string | null;
  debitAmount: number;
  creditAmount: number;
}

export interface JournalEntry {
  id: number;
  journalNumber: string;
  transactionDate: string;
  referenceType: string | null;
  referenceId: number | null;
  description: string;
  totalDebit: number;
  totalCredit: number;
  status: JournalStatus;
  createdById: number | null;
  createdByName: string | null;
  approvedById: number | null;
  approvedByName: string | null;
  approvedAt: string | null;
  reversedById: number | null;
  reversedByName: string | null;
  reversedAt: string | null;
  reversalReason: string | null;
  details?: JournalLine[];
  createdAt: string;
}

export interface JournalLineRequest {
  accountId: number;
  description: string | null;
  debitAmount: number | null;
  creditAmount: number | null;
}

export interface JournalEntryRequest {
  transactionDate: string;
  referenceType: string | null;
  description: string;
  details: JournalLineRequest[];
}

export interface JournalStats {
  totalEntries: number;
  postedEntries: number;
  draftEntries: number;
  reversedEntries: number;
}

// ------------------------------------------------------------------ dashboard

export interface RecentActivity {
  type: 'journal' | 'payment' | 'invoice' | string;
  referenceId: number | null;
  date: string | null;
  description: string;
  details: string | null;
  amount: number | null;
}

export interface AccountingDashboard {
  totalAssets: number;
  totalLiabilities: number;
  totalEquity: number;
  monthStart: string;
  monthlyRevenue: number;
  monthlyExpenses: number;
  totalAccounts: number;
  totalJournalEntries: number;
  totalReceivables: number;
  totalPayables: number;
  bankAccountsCount: number;
  totalCash: number;
  totalFixedAssets: number;
  currentRatio: number;
  cashPositionDays: number;
  debtToEquityRatio: number;
  profitMargin: number;
  recentActivity: RecentActivity[];
}

// ------------------------------------------------------------------ receivables

export interface CustomerInvoice {
  id: number;
  invoiceNumber: string;
  customerId: number | null;
  customerName: string | null;
  invoiceDate: string;
  dueDate: string;
  subtotal: number;
  taxAmount: number;
  totalAmount: number;
  amountPaid: number;
  amountDue: number;
  status: string;
  paidDate: string | null;
  currency: string;
  daysOverdue: number;
  overdue: boolean;
  agingCategory: string;
}

export interface ReceivableSummary {
  totalOutstanding: number;
  currentAmount: number;
  days31To60: number;
  days61To90: number;
  over90: number;
  over60: number;
  invoiceCount: number;
}

// ------------------------------------------------------------------ payables

export interface SupplierBill {
  id: number;
  billNumber: string;
  supplierInvoiceNumber: string | null;
  supplierId: number | null;
  supplierName: string | null;
  supplierContactPerson: string | null;
  billDate: string;
  dueDate: string;
  subtotal: number;
  taxAmount: number;
  totalAmount: number;
  paidAmount: number;
  outstandingAmount: number;
  status: string;
  description: string | null;
  purchaseOrderNumber: string | null;
  overdue: boolean;
  daysOverdue: number;
}

export interface PayableSummary {
  totalOutstanding: number;
  totalBills: number;
  overdueAmount: number;
  overdueCount: number;
  thisMonthPaid: number;
  dueThisWeekAmount: number;
  dueThisWeekCount: number;
}

export interface SupplierPaymentRequest {
  supplierBillId: number;
  amount: number;
  paymentDate: string;
  paymentMethod: string;
  bankAccountId: number | null;
  referenceNumber: string | null;
  notes: string | null;
}

export interface SupplierPayment {
  id: number;
  paymentNumber: string;
  supplierBillId: number;
  billNumber: string;
  amount: number;
  paymentDate: string;
}

// ------------------------------------------------------------------ bank & cash

export interface BankAccount {
  id: number;
  accountName: string;
  accountNumber: string;
  bankName: string;
  branch: string | null;
  accountType: string;
  currentBalance: number;
  openingBalance: number;
  chartOfAccountId: number | null;
  chartOfAccountCode: string | null;
  chartOfAccountName: string | null;
  isActive: boolean;
  isDefault: boolean;
  currency: string;
}

export interface BankTransaction {
  id: number;
  bankAccountId: number;
  bankAccountName: string;
  currency: string;
  transactionDate: string;
  transactionType: 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER_IN' | 'TRANSFER_OUT';
  amount: number;
  runningBalance: number | null;
  referenceNumber: string | null;
  description: string;
  payeePayer: string | null;
  isReconciled: boolean;
  journalEntryId: number | null;
  journalNumber: string | null;
}

export interface CashInflows {
  customerPayments: number;
  otherIncome: number;
  total: number;
}

export interface CashOutflows {
  supplierPayments: number;
  operatingExpenses: number;
  total: number;
}

export interface BankCashOverview {
  bankAccounts: BankAccount[];
  totalBalance: number;
  recentTransactions: BankTransaction[];
  monthStart: string;
  monthEnd: string;
  monthlyInflows: CashInflows;
  monthlyOutflows: CashOutflows;
}

// ------------------------------------------------------------------ fixed assets

export interface FixedAsset {
  id: number;
  assetCode: string;
  assetName: string;
  category: string;
  description: string | null;
  purchaseDate: string;
  purchaseCost: number;
  salvageValue: number;
  currentValue: number;
  accumulatedDepreciation: number;
  netBookValue: number;
  status: 'ACTIVE' | 'INACTIVE' | 'DISPOSED' | string;
}

export interface FixedAssetSummary {
  totalCost: number;
  totalDepreciation: number;
  netBookValue: number;
  totalCurrentValue: number;
  totalAssets: number;
}

// ------------------------------------------------------------------ budgets

export interface Budget {
  id: number;
  budgetName: string;
  budgetPeriod: string;
  description: string | null;
  startDate: string;
  endDate: string;
  status: 'DRAFT' | 'ACTIVE' | 'CLOSED';
  totalAmount: number;
  lineCount: number;
}

export interface BudgetSummary {
  totalBudgets: number;
  activeBudgets: number;
  thisYearBudgets: number;
  totalBudgetedAmount: number;
}

// ------------------------------------------------------------------ reports

export interface TrialBalanceRow {
  accountId: number;
  accountCode: string;
  accountName: string;
  accountType: AccountType;
  accountSubtype: AccountSubtype | null;
  balance: number;
  debit: number;
  credit: number;
}

export interface AccountTypeSummary {
  accountType: AccountType;
  total: number;
  count: number;
}

export interface BalanceSheetCheck {
  totalAssets: number;
  totalLiabilities: number;
  totalEquity: number;
  netIncome: number;
  liabilitiesAndEquity: number;
  difference: number;
  balanced: boolean;
}

export interface TrialBalance {
  asOfDate: string;
  accountType: AccountType | null;
  rows: TrialBalanceRow[];
  totalDebits: number;
  totalCredits: number;
  difference: number;
  balanced: boolean;
  accountTypeSummary: AccountTypeSummary[];
  balanceCheck: BalanceSheetCheck;
}
