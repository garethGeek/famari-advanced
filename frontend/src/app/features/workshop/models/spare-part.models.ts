export type SparePartStatus = 'ACTIVE' | 'DISCONTINUED' | 'OBSOLETE';
export type SparePartStockStatus = 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK';

/** GET /workshop/spare-parts (SparePartResponseDto). */
export interface SparePartDto {
  id: number;
  partNumber: string;
  name: string;
  description: string | null;
  category: string;
  /** Manufacturer. */
  brand: string | null;
  /** Compatible vehicles. */
  modelCompatibility: string | null;
  unitCost: number;
  stockQuantity: number;
  minimumStock: number;
  supplier: string | null;
  location: string | null;
  status: SparePartStatus;
  unit: string | null;
  warrantyPeriod: number | null;
  critical: boolean;
  stockStatus: SparePartStockStatus;
  lowStock: boolean;
  createdAt: string | null;
  updatedAt: string | null;
}

/** POST/PUT body. stockQuantity is the opening stock (ignored on update: use adjust-stock). */
export interface SparePartRequest {
  partNumber: string;
  name: string;
  description: string | null;
  category: string;
  supplier: string | null;
  brand: string | null;
  modelCompatibility: string | null;
  unitCost: number;
  stockQuantity: number | null;
  minimumStock: number;
  location: string | null;
  unit: string | null;
  warrantyPeriod: number | null;
  isCritical: boolean;
  status: SparePartStatus;
}

/** POST /workshop/spare-parts/{id}/adjust-stock. */
export interface StockAdjustmentRequest {
  stockChange: number;
  reason: string;
  notes: string | null;
}

export interface SparePartStats {
  totalParts: number;
  inStock: number;
  lowStock: number;
  outOfStock: number;
}
