import { BankAccountSummary, Option } from './finance-common.models';

export type CashReceiptPaymentMethod = 'CASH' | 'BANK_TRANSFER' | 'MOBILE_MONEY' | 'CHECK';
export type CashReceiptStatus = 'PENDING' | 'CONFIRMED' | 'CANCELLED';

export interface CashReceipt {
  id: number;
  receiptNumber: string;
  receiptDate: string;
  receivedFrom: string;
  amount: number;
  paymentMethod: CashReceiptPaymentMethod;
  bankAccountId: number | null;
  bankAccountName: string | null;
  bankAccount: BankAccountSummary | null;
  referenceNumber: string | null;
  status: CashReceiptStatus;
  description: string | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string;
}

export interface CashReceiptRequest {
  receiptDate: string;
  receivedFrom: string;
  amount: number | null;
  paymentMethod: CashReceiptPaymentMethod | '';
  bankAccountId: number | null;
  referenceNumber: string | null;
  status: CashReceiptStatus;
  description: string | null;
}

export interface CashReceiptSummary {
  todayTotal: number;
  monthTotal: number;
  pendingCount: number;
  totalReceipts: number;
}

export const CASH_RECEIPT_PAYMENT_METHODS: readonly Option<CashReceiptPaymentMethod>[] = [
  { value: 'CASH', label: 'Cash' },
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
  { value: 'MOBILE_MONEY', label: 'Mobile Money' },
  { value: 'CHECK', label: 'Check' },
];

export const CASH_RECEIPT_STATUSES: readonly Option<CashReceiptStatus>[] = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'CONFIRMED', label: 'Confirmed' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** Methods that need a bank account (PHP: required_if payment_method bank_transfer / mobile_money). */
export function needsBankAccount(method: string | null | undefined): boolean {
  return method === 'BANK_TRANSFER' || method === 'MOBILE_MONEY';
}
