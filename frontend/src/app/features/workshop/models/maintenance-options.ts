/** Dropdown values of the PHP workshop forms (stored as the "value", shown as the "label"). */
export interface Option<T = string> {
  value: T;
  label: string;
}

/** Maintenance record types (PHP workshop/maintenance/create, MaintenanceRecord::type_display). */
export const MAINTENANCE_RECORD_TYPES: Option[] = [
  { value: 'oil_change', label: 'Oil Change' },
  { value: 'tire_replacement', label: 'Tire Replacement' },
  { value: 'brake_service', label: 'Brake Service' },
  { value: 'engine_service', label: 'Engine Service' },
  { value: 'transmission_service', label: 'Transmission Service' },
  { value: 'inspection', label: 'Inspection' },
  { value: 'repair', label: 'General Repair' },
  { value: 'emergency', label: 'Emergency Repair' },
];

/** Schedule types with their service interval in months (PHP WorkshopController::calculateNextServiceDate). */
export const SCHEDULE_TYPES: (Option & { months: number })[] = [
  { value: 'oil_change', label: 'Oil Change', months: 3 },
  { value: 'tire_rotation', label: 'Tire Rotation', months: 6 },
  { value: 'brake_service', label: 'Brake Service', months: 12 },
  { value: 'engine_service', label: 'Engine Service', months: 12 },
  { value: 'inspection', label: 'Inspection', months: 6 },
  { value: 'transmission_service', label: 'Transmission Service', months: 24 },
  { value: 'coolant_flush', label: 'Coolant Flush', months: 24 },
  { value: 'filter_replacement', label: 'Filter Replacement', months: 6 },
  { value: 'general_maintenance', label: 'General Maintenance', months: 6 },
];

export const SCHEDULE_PRIORITIES: Option[] = [
  { value: 'NORMAL', label: 'Normal' },
  { value: 'HIGH', label: 'High' },
  { value: 'URGENT', label: 'Urgent' },
];

export const SCHEDULE_STATUSES: Option[] = [
  { value: 'SCHEDULED', label: 'Scheduled' },
  { value: 'IN_PROGRESS', label: 'In Progress' },
  { value: 'COMPLETED', label: 'Completed' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

export const REQUEST_PRIORITIES: Option[] = [
  { value: 'LOW', label: 'Low' },
  { value: 'MEDIUM', label: 'Medium' },
  { value: 'HIGH', label: 'High' },
  { value: 'URGENT', label: 'Urgent' },
];

export const REQUEST_TYPES: Option[] = [
  { value: 'PREVENTIVE', label: 'Preventive' },
  { value: 'CORRECTIVE', label: 'Corrective' },
  { value: 'EMERGENCY', label: 'Emergency' },
  { value: 'ROUTINE', label: 'Routine' },
];

export const REQUEST_STATUSES: Option[] = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'INSPECTING', label: 'Inspecting' },
  { value: 'PARTS_REQUESTED', label: 'Parts Requested' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'IN_PROGRESS', label: 'In Progress' },
  { value: 'COMPLETED', label: 'Completed' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** Priority -> suggested type (PHP requests/create script). */
export const TYPE_FOR_PRIORITY: Record<string, string> = {
  URGENT: 'EMERGENCY',
  HIGH: 'CORRECTIVE',
  MEDIUM: 'PREVENTIVE',
  LOW: 'ROUTINE',
};

/** Spare part categories (PHP workshop/parts/create). */
export const PART_CATEGORIES: Option[] = [
  { value: 'engine', label: 'Engine' },
  { value: 'transmission', label: 'Transmission' },
  { value: 'brakes', label: 'Brakes' },
  { value: 'suspension', label: 'Suspension' },
  { value: 'electrical', label: 'Electrical' },
  { value: 'body', label: 'Body' },
  { value: 'fluids', label: 'Fluids' },
  { value: 'filters', label: 'Filters' },
  { value: 'belts', label: 'Belts & Hoses' },
  { value: 'tires', label: 'Tires' },
  { value: 'other', label: 'Other' },
];

export const PART_UNITS: Option[] = [
  { value: 'piece', label: 'Piece' },
  { value: 'set', label: 'Set' },
  { value: 'kit', label: 'Kit' },
  { value: 'liter', label: 'Liter' },
  { value: 'gallon', label: 'Gallon' },
  { value: 'meter', label: 'Meter' },
  { value: 'foot', label: 'Foot' },
  { value: 'kg', label: 'Kilogram' },
  { value: 'lb', label: 'Pound' },
];

export const PART_STATUSES: Option[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'DISCONTINUED', label: 'Discontinued' },
  { value: 'OBSOLETE', label: 'Obsolete' },
];

export const STOCK_LEVELS: Option[] = [
  { value: 'IN_STOCK', label: 'In Stock' },
  { value: 'LOW_STOCK', label: 'Low Stock' },
  { value: 'OUT_OF_STOCK', label: 'Out of Stock' },
];

/** Reasons of the "Update Stock" modal (PHP workshop/parts/index). */
export const STOCK_REASONS: Option[] = [
  { value: 'purchase', label: 'New Purchase' },
  { value: 'used', label: 'Used in Maintenance' },
  { value: 'damaged', label: 'Damaged/Defective' },
  { value: 'returned', label: 'Returned to Supplier' },
  { value: 'adjustment', label: 'Stock Adjustment' },
];

export const PURCHASE_ORDER_STATUSES: Option[] = [
  { value: 'PENDING', label: 'Pending' },
  { value: 'APPROVED', label: 'Approved' },
  { value: 'ORDERED', label: 'Ordered' },
  { value: 'RECEIVED', label: 'Received' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** Label of a value, or the value itself. */
export function optionLabel(options: Option[], value: string | null | undefined): string {
  if (!value) {
    return '';
  }
  return options.find((o) => o.value === value)?.label ?? value;
}

/** Today as yyyy-MM-dd in local time. */
export function todayIso(): string {
  return toIsoDate(new Date());
}

/** Date -> yyyy-MM-dd (local time). */
export function toIsoDate(d: Date): string {
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

/** First 10 characters (yyyy-MM-dd) of an API date or date-time, or ''. */
export function datePart(value: string | null | undefined): string {
  return value ? value.substring(0, 10) : '';
}
