import { InventoryItemStatus, StockLevel, StockMovementType, SupplierStatus } from '../models/inventory.models';

/** Select options and badge colors used by the inventory screens. */

export const ITEM_STATUSES: { value: InventoryItemStatus; label: string }[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
  { value: 'DISCONTINUED', label: 'Discontinued' },
];

export const SUPPLIER_STATUSES: { value: SupplierStatus; label: string }[] = [
  { value: 'ACTIVE', label: 'Active' },
  { value: 'INACTIVE', label: 'Inactive' },
];

export const STOCK_LEVELS: { value: StockLevel; label: string }[] = [
  { value: 'IN_STOCK', label: 'In stock' },
  { value: 'LOW_STOCK', label: 'Low stock' },
  { value: 'OUT_OF_STOCK', label: 'Out of stock' },
  { value: 'OVERSTOCK', label: 'Overstock' },
];

export const MOVEMENT_TYPES: { value: StockMovementType; label: string }[] = [
  { value: 'IN', label: 'Stock In' },
  { value: 'OUT', label: 'Stock Out' },
  { value: 'ADJUSTMENT', label: 'Adjustment' },
];

/** Same colors as the PHP model accessors (status_badge, stock_status_badge). */
const ITEM_STATUS_COLORS: Record<InventoryItemStatus, string> = { ACTIVE: 'success', INACTIVE: 'danger', DISCONTINUED: 'warning' };
const STOCK_LEVEL_COLORS: Record<StockLevel, string> = { OUT_OF_STOCK: 'danger', LOW_STOCK: 'warning', IN_STOCK: 'success', OVERSTOCK: 'info' };
const MOVEMENT_TYPE_COLORS: Record<StockMovementType, string> = { IN: 'success', OUT: 'danger', ADJUSTMENT: 'info' };

export function itemStatusColor(status: InventoryItemStatus | null | undefined): string {
  return status ? ITEM_STATUS_COLORS[status] : 'secondary';
}

export function stockLevelColor(level: StockLevel | null | undefined): string {
  return level ? STOCK_LEVEL_COLORS[level] : 'secondary';
}

export function movementTypeColor(type: StockMovementType | null | undefined): string {
  return type ? MOVEMENT_TYPE_COLORS[type] : 'secondary';
}

export function movementTypeLabel(type: StockMovementType | null | undefined): string {
  return MOVEMENT_TYPES.find((t) => t.value === type)?.label ?? '';
}

/** Today in yyyy-MM-dd (local time) for date inputs. */
export function todayIso(): string {
  const d = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

/** Trims a text value and turns '' into null (optional API fields). */
export function blankToNull(value: string | null | undefined): string | null {
  const v = (value ?? '').trim();
  return v ? v : null;
}
