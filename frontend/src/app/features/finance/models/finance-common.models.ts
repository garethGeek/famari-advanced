/** Shapes shared by the finance screens (backend finance-module dto/related and dto/payment). */

export interface CustomerSummary {
  id: number;
  name: string;
  email: string | null;
  phone: string | null;
  address: string | null;
  city: string | null;
  postalCode: string | null;
  country: string | null;
}

export interface TripSummary {
  id: number;
  label: string;
  origin: string | null;
  destination: string | null;
  departureTime: string | null;
  status: string | null;
}

export interface OrderSummary {
  id: number;
  orderNumber: string;
  status: string | null;
  createdAt: string | null;
}

export interface VehicleSummary {
  id: number;
  label: string;
  make: string | null;
  model: string | null;
  registrationNumber: string | null;
  year: number | null;
  type: string | null;
  status: string | null;
  currentMileage: number | null;
}

export interface BankAccountSummary {
  id: number;
  accountName: string;
  accountNumber: string | null;
  bankName: string | null;
}

/** POST .../{id}/payment body (income and revenue). */
export interface PaymentRequest {
  paymentAmount: number | null;
  paymentDate: string;
  paymentMethod: string;
  referenceNumber: string | null;
  notes: string | null;
}

export interface Option<T extends string = string> {
  value: T;
  label: string;
}

/** Currency choices of the PHP forms. */
export const CURRENCIES: readonly Option[] = [
  { value: 'TZS', label: 'TZS - Tanzanian Shilling' },
  { value: 'USD', label: 'USD - US Dollar' },
  { value: 'EUR', label: 'EUR - Euro' },
];

/** Payment methods of the PHP income forms (stored as text). */
export const INCOME_PAYMENT_METHODS: readonly Option[] = [
  { value: 'cash', label: 'Cash' },
  { value: 'bank_transfer', label: 'Bank Transfer' },
  { value: 'mobile_money', label: 'Mobile Money' },
  { value: 'cheque', label: 'Cheque' },
  { value: 'credit_card', label: 'Credit Card' },
  { value: 'other', label: 'Other' },
];

/** Payment methods of the PHP revenue forms and payment modal (stored as text). */
export const REVENUE_PAYMENT_METHODS: readonly Option[] = [
  { value: 'cash', label: 'Cash' },
  { value: 'bank_transfer', label: 'Bank Transfer' },
  { value: 'mobile_money', label: 'Mobile Money' },
  { value: 'check', label: 'Check' },
  { value: 'credit_card', label: 'Credit Card' },
];

/** Label of a stored option value, or the humanized value. */
export function optionLabel(options: readonly Option[], value: string | null | undefined): string {
  if (!value) {
    return '';
  }
  return options.find((o) => o.value === value)?.label ?? value.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
}
