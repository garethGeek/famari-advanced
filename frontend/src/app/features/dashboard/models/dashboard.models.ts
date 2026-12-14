/** Mirrors com.famari.dashboard.dto.dashboard (GET /api/v1/dashboard...). Money and rates are numbers (BigDecimal). */

export interface StatusCount {
  status: string;
  count: number;
}

export interface FleetStats {
  totalVehicles: number;
  activeVehicles: number;
  fleetUtilization: number;
  vehiclesByStatus: StatusCount[];
  totalDrivers: number;
  driversOnTrips: number;
  driverUtilization: number;
}

export interface TripStats {
  activeTrips: number;
  completedToday: number;
  completedThisMonth: number;
  totalDistanceThisMonth: number;
}

export interface RevenueBreakdown {
  trips: number;
  invoices: number;
  customerPayments: number;
  cashReceipts: number;
  income: number;
  total: number;
}

export interface FinanceStats {
  currency: string;
  todayRevenue: number;
  monthlyRevenue: number;
  todayRevenueBreakdown: RevenueBreakdown;
  monthlyRevenueBreakdown: RevenueBreakdown;
  todayExpenses: number;
  monthlyOperatingExpenses: number;
  monthlySupplierBills: number;
  monthlyExpenses: number;
  monthlyProfit: number;
  profitMargin: number;
  revenuePerVehicle: number;
}

export interface MaintenanceStats {
  vehiclesDue: number;
  alertWindowDays: number;
  pendingRequests: number;
  inProgressRequests: number;
}

export interface FuelStats {
  consumedToday: number;
  consumedThisMonth: number;
  /** Litres per 100 km this month. */
  efficiency: number;
}

export interface HrStats {
  totalEmployees: number;
  presentToday: number;
  attendanceRate: number;
  totalZktecoDevices: number;
  activeZktecoDevices: number;
  /** Gross pay of this month's payroll runs (cancelled runs excluded). */
  monthlyPayroll: number | null;
}

export interface CustomerStats {
  totalCustomers: number;
  newThisMonth: number;
  newLastMonth: number;
  growthRate: number;
}

export type InventorySource = 'INVENTORY_ITEMS' | 'SPARE_PARTS';

export interface InventoryStats {
  source: InventorySource;
  totalItems: number;
  lowStockItems: number;
  outOfStockItems: number;
  stockValue: number;
}

export interface BankingStats {
  totalBankBalance: number;
  cashOnHand: number;
  todayBankTransactions: number;
}

export interface TrackingStats {
  totalDevices: number;
  onlineDevices: number;
  onlineWindowMinutes: number;
  trackedVehicles: number;
  activeFuelSensors: number;
  activeVehicleTrips: number;
}

export interface DashboardSummary {
  hasData: boolean;
  generatedAt: string;
  fleet: FleetStats;
  trips: TripStats;
  finance: FinanceStats;
  maintenance: MaintenanceStats;
  fuel: FuelStats;
  hr: HrStats;
  customers: CustomerStats;
  inventory: InventoryStats;
  banking: BankingStats;
  tracking: TrackingStats;
}

export type VehicleActivityStatus = 'ON_TRIP' | 'MAINTENANCE' | 'MAINTENANCE_DUE' | 'AVAILABLE' | 'IN_USE' | 'OUT_OF_SERVICE';

export interface VehicleActivity {
  vehicleId: number;
  registrationNumber: string;
  vehicleName: string;
  driverName: string | null;
  status: VehicleActivityStatus;
  vehicleStatus: string | null;
  activeTrips: number;
  lastActivityAt: string | null;
  maintenanceDue: boolean;
}

export type RecentActivityType = 'TRIP' | 'EMPLOYEE' | 'VEHICLE' | 'CUSTOMER' | 'MAINTENANCE';

export interface RecentActivity {
  type: RecentActivityType;
  referenceId: number;
  title: string;
  description: string;
  status: string | null;
  amount: number | null;
  occurredAt: string;
}

export type UpcomingMaintenanceSource = 'SCHEDULED' | 'MAINTENANCE_RECORD';

export interface UpcomingMaintenance {
  id: number;
  source: UpcomingMaintenanceSource;
  vehicleId: number | null;
  vehicleRegistration: string;
  vehicleName: string;
  serviceType: string;
  dueDate: string;
  nextDate: string | null;
  priority: 'NORMAL' | 'HIGH' | 'URGENT' | string;
  daysUntil: number;
}
