/** Mirrors com.famari.fuel.dto.record.* */

/** fuel_records.fuel_type values (lower-case, as stored by the PHP system). */
export type FuelRecordFuelType = 'petrol' | 'diesel';

export const FUEL_RECORD_TYPES: { value: FuelRecordFuelType; label: string; suggestedPrice: number }[] = [
  // Suggested TZS prices from the PHP form, used only when the price field is empty
  { value: 'petrol', label: 'Petrol', suggestedPrice: 2800 },
  { value: 'diesel', label: 'Diesel', suggestedPrice: 2600 },
];

export interface FuelRecord {
  id: number;
  vehicleId: number | null;
  vehicleRegistrationNumber: string | null;
  vehicleName: string | null;
  driverId: number | null;
  driverName: string | null;
  fuelType: FuelRecordFuelType;
  fuelDate: string;
  liters: number;
  pricePerLiter: number;
  totalCost: number;
  odometerReading: number | null;
  fuelStation: string | null;
  notes: string | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface FuelRecordRequest {
  vehicleId: number | null;
  driverId: number | null;
  fuelType: FuelRecordFuelType | '';
  liters: number | null;
  pricePerLiter: number | null;
  odometerReading: number | null;
  fuelDate: string;
  fuelStation: string | null;
  notes: string | null;
}

export interface FuelRecordSummary {
  totalCost: number;
  totalLiters: number;
  monthlyTotal: number;
  monthStart: string;
  averagePricePerLiter: number;
  totalRecords: number;
}
