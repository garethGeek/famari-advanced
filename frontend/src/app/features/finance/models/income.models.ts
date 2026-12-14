import { CustomerSummary, Option, OrderSummary, TripSummary } from './finance-common.models';

export type IncomeCategory =
  | 'FREIGHT_SERVICES' | 'LOGISTICS_SERVICES' | 'STORAGE_WAREHOUSING' | 'FUEL_SURCHARGE' | 'HANDLING_CHARGES'
  | 'INSURANCE_SERVICES' | 'CONSULTING_SERVICES' | 'MAINTENANCE_SERVICES' | 'RENTAL_INCOME' | 'COMMISSION'
  | 'INTEREST_INCOME' | 'OTHER_INCOME';
export type IncomeType = 'RECURRING' | 'ONE_TIME' | 'CONTRACT_BASED';
export type IncomeFrequency = 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'QUARTERLY' | 'ANNUALLY' | 'ONE_TIME';
export type IncomeStatus = 'PENDING' | 'RECEIVED' | 'PARTIAL' | 'OVERDUE' | 'CANCELLED';

export interface Income {
  id: number;
  incomeNumber: string;
  title: string;
  description: string | null;
  customerId: number | null;
  customerName: string | null;
  customer: CustomerSummary | null;
  tripId: number | null;
  trip: TripSummary | null;
  orderId: number | null;
  order: OrderSummary | null;
  category: IncomeCategory;
  incomeType: IncomeType;
  grossAmount: number;
  taxAmount: number;
  discountAmount: number;
  netAmount: number;
  amountReceived: number;
  amountDue: number;
  incomeDate: string;
  dueDate: string | null;
  paymentStatus: IncomeStatus;
  overdue: boolean;
  paymentMethod: string | null;
  referenceNumber: string | null;
  invoiceNumber: string | null;
  currency: string;
  exchangeRate: number;
  frequency: IncomeFrequency | null;
  nextOccurrence: string | null;
  isRecurring: boolean;
  isActive: boolean;
  notes: string | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string;
}

export interface IncomeRequest {
  title: string;
  description: string | null;
  customerId: number | null;
  tripId: number | null;
  orderId: number | null;
  category: IncomeCategory | '';
  incomeType: IncomeType | '';
  grossAmount: number | null;
  taxAmount: number | null;
  discountAmount: number | null;
  incomeDate: string;
  dueDate: string | null;
  paymentMethod: string | null;
  referenceNumber: string | null;
  invoiceNumber: string | null;
  currency: string;
  exchangeRate: number | null;
  frequency: IncomeFrequency | null;
  isRecurring: boolean;
  notes: string | null;
}

export interface IncomeSummary {
  totalIncome: number;
  pendingIncome: number;
  overdueIncome: number;
  receivedIncome: number;
  totalRecords: number;
}

export const INCOME_CATEGORIES: readonly Option<IncomeCategory>[] = [
  { value: 'FREIGHT_SERVICES', label: 'Freight Services' },
  { value: 'LOGISTICS_SERVICES', label: 'Logistics Services' },
  { value: 'STORAGE_WAREHOUSING', label: 'Storage & Warehousing' },
  { value: 'FUEL_SURCHARGE', label: 'Fuel Surcharge' },
  { value: 'HANDLING_CHARGES', label: 'Handling Charges' },
  { value: 'INSURANCE_SERVICES', label: 'Insurance Services' },
  { value: 'CONSULTING_SERVICES', label: 'Consulting Services' },
  { value: 'MAINTENANCE_SERVICES', label: 'Maintenance Services' },
  { value: 'RENTAL_INCOME', label: 'Rental Income' },
  { value: 'COMMISSION', label: 'Commission' },
  { value: 'INTEREST_INCOME', label: 'Interest Income' },
  { value: 'OTHER_INCOME', label: 'Other Income' },
];

export const INCOME_TYPES: readonly Option<IncomeType>[] = [
  { value: 'ONE_TIME', label: 'One Time' },
  { value: 'RECURRING', label: 'Recurring' },
  { value: 'CONTRACT_BASED', label: 'Contract Based' },
];

export const INCOME_FREQUENCIES: readonly Option<IncomeFrequency>[] = [
  { value: 'ONE_TIME', label: 'One Time' },
  { value: 'DAILY', label: 'Daily' },
  { value: 'WEEKLY', label: 'Weekly' },
  { value: 'MONTHLY', label: 'Monthly' },
  { value: 'QUARTERLY', label: 'Quarterly' },
  { value: 'ANNUALLY', label: 'Annually' },
];

export const INCOME_STATUSES: readonly Option<IncomeStatus>[] = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'RECEIVED', label: 'Received' },
  { value: 'PARTIAL', label: 'Partial' },
  { value: 'OVERDUE', label: 'Overdue' },
  { value: 'CANCELLED', label: 'Cancelled' },
];
