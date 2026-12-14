import { Option, VehicleSummary } from './finance-common.models';

export type ExpensePaymentMethod = 'CASH' | 'CARD' | 'BANK_TRANSFER' | 'CHECK';

export interface Expense {
  id: number;
  category: string;
  categoryLabel: string;
  description: string;
  amount: number;
  expenseDate: string;
  vehicleId: number | null;
  vehicleLabel: string | null;
  vehicle: VehicleSummary | null;
  receiptNumber: string | null;
  vendor: string | null;
  paymentMethod: ExpensePaymentMethod | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string;
}

export interface ExpenseRequest {
  category: string;
  description: string;
  amount: number | null;
  expenseDate: string;
  vehicleId: number | null;
  receiptNumber: string | null;
  vendor: string | null;
  paymentMethod: ExpensePaymentMethod | null;
}

export interface ExpenseCategoryTotal {
  category: string;
  label: string;
  total: number;
  count: number;
}

export interface ExpenseSummary {
  totalExpenses: number;
  thisMonth: number;
  averagePerMonth: number;
  totalRecords: number;
  byCategory: ExpenseCategoryTotal[];
}

/** Category options of the PHP expense forms (stored lower-case). */
export const EXPENSE_CATEGORIES: readonly Option[] = [
  { value: 'fuel', label: 'Fuel' },
  { value: 'maintenance', label: 'Maintenance' },
  { value: 'insurance', label: 'Insurance' },
  { value: 'registration', label: 'Registration' },
  { value: 'tolls', label: 'Tolls' },
  { value: 'parking', label: 'Parking' },
  { value: 'office', label: 'Office Supplies' },
  { value: 'utilities', label: 'Utilities' },
  { value: 'salaries', label: 'Salaries' },
  { value: 'other', label: 'Other' },
];

export const EXPENSE_PAYMENT_METHODS: readonly Option<ExpensePaymentMethod>[] = [
  { value: 'CASH', label: 'Cash' },
  { value: 'CARD', label: 'Card' },
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
  { value: 'CHECK', label: 'Check' },
];
