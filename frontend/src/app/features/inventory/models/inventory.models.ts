/** Shapes of the inventory API (backend inventory-module DTOs). */

export type InventoryItemStatus = 'ACTIVE' | 'INACTIVE' | 'DISCONTINUED';
export type StockLevel = 'OUT_OF_STOCK' | 'LOW_STOCK' | 'IN_STOCK' | 'OVERSTOCK';
export type SupplierStatus = 'ACTIVE' | 'INACTIVE';
export type StockMovementType = 'IN' | 'OUT' | 'ADJUSTMENT';

/** GET /inventory/items, /inventory/items/{id} */
export interface InventoryItemDto {
  id: number;
  /** "Item Code". */
  sku: string;
  name: string;
  description: string | null;
  category: string | null;
  quantityInStock: number;
  minimumStockLevel: number;
  maximumStockLevel: number | null;
  unitPrice: number | null;
  unitOfMeasure: string | null;
  location: string | null;
  status: InventoryItemStatus | null;
  stockLevel: StockLevel;
  stockValue: number;
  supplierId: number | null;
  supplierName: string | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

/** POST /inventory/items, PUT /inventory/items/{id} */
export interface InventoryItemRequest {
  sku: string;
  name: string;
  description: string | null;
  category: string | null;
  quantityInStock: number;
  minimumStockLevel: number;
  maximumStockLevel: number | null;
  unitPrice: number | null;
  unitOfMeasure: string | null;
  location: string | null;
  status: InventoryItemStatus;
  supplierId: number | null;
}

/** GET /inventory/items/stats */
export interface InventoryStatsDto {
  totalItems: number;
  activeItems: number;
  lowStockItems: number;
  outOfStockItems: number;
  totalStockValue: number;
}

/** GET /inventory/suppliers, /inventory/suppliers/{id} */
export interface SupplierDto {
  id: number;
  name: string;
  contactPerson: string | null;
  phone: string | null;
  email: string | null;
  address: string | null;
  taxNumber: string | null;
  status: SupplierStatus;
  /** Detail endpoint only. */
  itemCount: number | null;
  createdAt: string;
  createdBy: string | null;
  updatedAt: string | null;
  updatedBy: string | null;
}

/** POST /inventory/suppliers, PUT /inventory/suppliers/{id} */
export interface SupplierRequest {
  name: string;
  contactPerson: string | null;
  phone: string | null;
  email: string | null;
  address: string | null;
  taxNumber: string | null;
  status: SupplierStatus;
}

/** GET /inventory/movements, /inventory/movements/{id} */
export interface StockMovementDto {
  id: number;
  movementDate: string;
  type: StockMovementType;
  /** As stored: positive for IN/OUT, signed for ADJUSTMENT. */
  quantity: number;
  /** Effect on the stock (signed). */
  quantityChange: number;
  reference: string | null;
  notes: string | null;
  unitCost: number | null;
  totalCost: number | null;
  inventoryItemId: number;
  itemName: string;
  itemSku: string;
  unitOfMeasure: string | null;
  currentStock: number;
  minimumStockLevel: number;
  lowStock: boolean;
  createdBy: string | null;
  createdAt: string;
}

/** POST /inventory/movements */
export interface StockMovementRequest {
  inventoryItemId: number;
  type: StockMovementType;
  /** IN/OUT: at least 1. ADJUSTMENT: signed change, not zero. */
  quantity: number;
  movementDate: string;
  reference: string | null;
  notes: string | null;
  unitCost: number | null;
}
