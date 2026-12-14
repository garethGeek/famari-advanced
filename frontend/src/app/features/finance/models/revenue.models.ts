import { CustomerSummary, Option, OrderSummary, TripSummary } from './finance-common.models';

export type RevenueCategory = 'FREIGHT' | 'LOGISTICS' | 'STORAGE' | 'FUEL_SURCHARGE' | 'HANDLING' | 'OTHER';
export type RevenueStatus = 'PENDING' | 'RECEIVED' | 'PARTIAL' | 'OVERDUE';

export interface Revenue {
  id: number;
  revenueNumber: string;
  customerId: number | null;
  customerName: string | null;
  customer: CustomerSummary | null;
  tripId: number | null;
  trip: TripSummary | null;
  orderId: number | null;
  order: OrderSummary | null;
  description: string;
  category: RevenueCategory;
  amount: number;
  taxAmount: number;
  totalAmount: number;
  revenueDate: string;
  paymentStatus: RevenueStatus;
  amountReceived: number;
  amountDue: number;
  overdue: boolean;
  daysOverdue: number;
  paymentMethod: string | null;
  referenceNumber: string | null;
  currency: string;
  exchangeRate: number;
  notes: string | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string;
}

export interface RevenueRequest {
  customerId: number | null;
  tripId: number | null;
  orderId: number | null;
  description: string;
  category: RevenueCategory | '';
  amount: number | null;
  taxAmount: number | null;
  revenueDate: string;
  paymentMethod: string | null;
  referenceNumber: string | null;
  currency: string;
  exchangeRate: number | null;
  notes: string | null;
  /** Edit form only. */
  paymentStatus?: RevenueStatus | null;
  /** Edit form only. */
  amountReceived?: number | null;
}

export interface RevenueSummary {
  totalRevenue: number;
  pendingRevenue: number;
  overdueRevenue: number;
  receivedRevenue: number;
  totalRecords: number;
}

export const REVENUE_CATEGORIES: readonly Option<RevenueCategory>[] = [
  { value: 'FREIGHT', label: 'Freight Services' },
  { value: 'LOGISTICS', label: 'Logistics Services' },
  { value: 'STORAGE', label: 'Storage & Warehousing' },
  { value: 'FUEL_SURCHARGE', label: 'Fuel Surcharge' },
  { value: 'HANDLING', label: 'Handling Charges' },
  { value: 'OTHER', label: 'Other Services' },
];

export const REVENUE_STATUSES: readonly Option<RevenueStatus>[] = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'PARTIAL', label: 'Partial' },
  { value: 'RECEIVED', label: 'Received' },
  { value: 'OVERDUE', label: 'Overdue' },
];
