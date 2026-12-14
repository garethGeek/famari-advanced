/** Mirrors com.famari.fuel.dto.station.* */

/** Brand choices of the PHP form. */
export const FUEL_STATION_BRANDS = ['Shell', 'BP', 'Exxon Mobil', 'Sunoco', 'Chevron', 'Texaco', 'Other'];

/** Service checkboxes of the PHP form (value stored in the services JSON array). */
export const FUEL_STATION_SERVICES: { value: string; label: string; icon: string }[] = [
  { value: 'car_wash', label: 'Car Wash', icon: 'droplet' },
  { value: 'repair', label: 'Repair Service', icon: 'wrench' },
  { value: 'convenience_store', label: 'Store', icon: 'shop' },
  { value: 'atm', label: 'ATM', icon: 'cash-coin' },
];

export interface FuelStation {
  id: number;
  name: string;
  brand: string | null;
  address: string;
  city: string;
  state: string | null;
  postalCode: string | null;
  fullAddress: string;
  phone: string | null;
  latitude: number | null;
  longitude: number | null;
  active: boolean;
  currentDieselPrice: number | null;
  currentPetrolPrice: number | null;
  services: string[];
  notes: string | null;
  createdAt: string;
  updatedAt: string | null;
}

export interface FuelStationRequest {
  name: string;
  brand: string | null;
  address: string;
  city: string;
  state: string | null;
  postalCode: string | null;
  phone: string | null;
  latitude: number | null;
  longitude: number | null;
  currentDieselPrice: number | null;
  currentPetrolPrice: number | null;
  services: string[];
  notes: string | null;
  active?: boolean | null;
}

export interface FuelStationSummary {
  totalStations: number;
  averageDieselPrice: number;
  averagePetrolPrice: number;
  brands: number;
}
