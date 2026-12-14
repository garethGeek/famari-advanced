import { CustomerSummary, Option, OrderSummary, TripSummary } from './finance-common.models';

export type InvoiceStatus = 'DRAFT' | 'PENDING' | 'PARTIAL' | 'PAID' | 'OVERDUE' | 'CANCELLED';
export type InvoicePaymentMethod = 'CASH' | 'BANK_TRANSFER' | 'CHEQUE' | 'CARD' | 'MOBILE_MONEY';

export interface InvoiceLineItem {
  id: number;
  description: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
}

export interface InvoicePayment {
  id: number;
  paymentNumber: string | null;
  paymentDate: string;
  amount: number;
  paymentMethod: InvoicePaymentMethod | null;
  referenceNumber: string | null;
  notes: string | null;
  currency: string | null;
  createdBy: string | null;
  createdAt: string | null;
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  customerId: number | null;
  customerName: string | null;
  customer: CustomerSummary | null;
  tripId: number | null;
  trip: TripSummary | null;
  orderId: number | null;
  order: OrderSummary | null;
  invoiceDate: string;
  dueDate: string;
  subtotal: number;
  taxAmount: number;
  discountAmount: number;
  totalAmount: number;
  amountPaid: number;
  amountDue: number;
  status: InvoiceStatus;
  paidDate: string | null;
  paymentTerms: string | null;
  notes: string | null;
  currency: string;
  exchangeRate: number;
  overdue: boolean;
  daysOverdue: number;
  agingCategory: string | null;
  /** Detail only. */
  lineItems?: InvoiceLineItem[] | null;
  /** Detail only. */
  payments?: InvoicePayment[] | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string;
}

export interface InvoiceLineItemRequest {
  description: string;
  quantity: number | null;
  unitPrice: number | null;
}

export interface InvoiceRequest {
  customerId: number | null;
  tripId: number | null;
  orderId: number | null;
  invoiceDate: string;
  dueDate: string;
  taxAmount: number | null;
  discountAmount: number | null;
  paymentTerms: string | null;
  currency: string;
  exchangeRate: number | null;
  notes: string | null;
  lineItems: InvoiceLineItemRequest[];
}

export interface InvoicePaymentRequest {
  paymentAmount: number | null;
  paymentDate: string;
  paymentMethod: InvoicePaymentMethod | '';
  referenceNumber: string | null;
  notes: string | null;
}

export interface InvoiceSummary {
  totalInvoiced: number;
  pendingAmount: number;
  overdueAmount: number;
  paidAmount: number;
  totalInvoices: number;
}

export const INVOICE_STATUSES: readonly Option<InvoiceStatus>[] = [
  { value: 'DRAFT', label: 'Draft' },
  { value: 'PENDING', label: 'Pending' },
  { value: 'PARTIAL', label: 'Partial' },
  { value: 'PAID', label: 'Paid' },
  { value: 'OVERDUE', label: 'Overdue' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** customer_payments.payment_method values (the PHP "other" option has no column value). */
export const INVOICE_PAYMENT_METHODS: readonly Option<InvoicePaymentMethod>[] = [
  { value: 'CASH', label: 'Cash' },
  { value: 'BANK_TRANSFER', label: 'Bank Transfer' },
  { value: 'MOBILE_MONEY', label: 'Mobile Money' },
  { value: 'CHEQUE', label: 'Cheque' },
  { value: 'CARD', label: 'Credit Card' },
];

export const PAYMENT_TERMS: readonly Option[] = [
  { value: 'net_15', label: 'Net 15 days' },
  { value: 'net_30', label: 'Net 30 days' },
  { value: 'net_60', label: 'Net 60 days' },
  { value: 'due_on_receipt', label: 'Due on Receipt' },
  { value: 'cash_on_delivery', label: 'Cash on Delivery' },
];

/** A payment can be recorded while something is due and the invoice is not paid or cancelled. */
export function canPayInvoice(invoice: Pick<Invoice, 'status' | 'amountDue'> | null | undefined): boolean {
  return !!invoice && invoice.amountDue > 0 && invoice.status !== 'PAID' && invoice.status !== 'CANCELLED';
}
