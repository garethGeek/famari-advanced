package com.famari.dashboard.serviceimpl.dashboard;

import com.famari.common.constants.AppConstants;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.dashboard.constants.DashboardConstants;
import com.famari.dashboard.dto.dashboard.BankingStatsDto;
import com.famari.dashboard.dto.dashboard.CustomerStatsDto;
import com.famari.dashboard.dto.dashboard.DashboardSummaryResponseDto;
import com.famari.dashboard.dto.dashboard.FinanceStatsDto;
import com.famari.dashboard.dto.dashboard.FleetStatsDto;
import com.famari.dashboard.dto.dashboard.FuelStatsDto;
import com.famari.dashboard.dto.dashboard.HrStatsDto;
import com.famari.dashboard.dto.dashboard.InventoryStatsDto;
import com.famari.dashboard.dto.dashboard.MaintenanceStatsDto;
import com.famari.dashboard.dto.dashboard.RevenueBreakdownDto;
import com.famari.dashboard.dto.dashboard.StatusCountDto;
import com.famari.dashboard.dto.dashboard.TrackingStatsDto;
import com.famari.dashboard.dto.dashboard.TripStatsDto;
import com.famari.dashboard.enums.dashboard.InventorySource;
import com.famari.dashboard.repository.dashboard.FinanceStatsRepository;
import com.famari.dashboard.repository.dashboard.FleetStatsRepository;
import com.famari.dashboard.repository.dashboard.OperationsStatsRepository;
import com.famari.dashboard.repository.dashboard.OperationsStatsRepository.StockTotals;
import com.famari.dashboard.repository.dashboard.PeopleStatsRepository;
import com.famari.dashboard.repository.dashboard.TrackingStatsRepository;
import com.famari.dashboard.repository.dashboard.TripStatsRepository;
import com.famari.dashboard.repository.dashboard.TripStatsRepository.TripTotals;
import com.famari.dashboard.service.dashboard.DashboardSummaryService;
import com.famari.dashboard.util.DateRange;
import com.famari.fleet.enums.driver.DriverStatus;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.tracking.enums.fuelsensor.FuelSensorStatus;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Ports the figures of PHP DashboardController@index. Every number is one COUNT/SUM query; nothing is loaded
 * into memory. The PHP fallbacks that guessed column names (quantity_liters, current_stock, balance…) are replaced
 * by the real columns of the schema.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardSummaryServiceImpl implements DashboardSummaryService {

    private final FleetStatsRepository fleetStats;
    private final TripStatsRepository tripStats;
    private final FinanceStatsRepository financeStats;
    private final OperationsStatsRepository operationsStats;
    private final PeopleStatsRepository peopleStats;
    private final TrackingStatsRepository trackingStats;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponseDto getSummary() {
        LocalDate today = DateUtil.today();
        DateRange day = DateRange.day(today);
        DateRange month = DateRange.month(today);

        TripTotals tripsToday = tripStats.totals(DashboardConstants.COMPLETED_TRIP_STATUSES, day);
        TripTotals tripsThisMonth = tripStats.totals(DashboardConstants.COMPLETED_TRIP_STATUSES, month);

        FleetStatsDto fleet = fleetStats();
        TripStatsDto trips = TripStatsDto.builder()
                .activeTrips(tripStats.countByStatus(DashboardConstants.ACTIVE_TRIP_STATUSES))
                .completedToday(tripsToday.count())
                .completedThisMonth(tripsThisMonth.count())
                .totalDistanceThisMonth(tripsThisMonth.distance())
                .build();
        FinanceStatsDto finance = financeStats(day, month, tripsToday, tripsThisMonth, fleet.getTotalVehicles());
        HrStatsDto hr = hrStats(today);
        CustomerStatsDto customers = customerStats(today);

        return DashboardSummaryResponseDto.builder()
                .hasData(hasData(fleet, hr, customers))
                .generatedAt(DateUtil.now())
                .fleet(fleet)
                .trips(trips)
                .finance(finance)
                .maintenance(maintenanceStats(today))
                .fuel(fuelStats(day, month, tripsThisMonth.distance()))
                .hr(hr)
                .customers(customers)
                .inventory(inventoryStats())
                .banking(bankingStats(day, month))
                .tracking(trackingStats())
                .build();
    }

    // ---- Sections ------------------------------------------------------------------------------------------------

    private FleetStatsDto fleetStats() {
        Map<VehicleStatus, Long> byStatus = fleetStats.countVehiclesByStatus();
        long total = byStatus.values().stream().mapToLong(Long::longValue).sum();
        long active = DashboardConstants.ACTIVE_VEHICLE_STATUSES.stream().mapToLong(s -> byStatus.getOrDefault(s, 0L)).sum();
        List<StatusCountDto> statusCounts = Arrays.stream(VehicleStatus.values())
                .map(s -> new StatusCountDto(s.name(), byStatus.getOrDefault(s, 0L)))
                .toList();

        long drivers = fleetStats.countDriversByStatus(DriverStatus.ACTIVE);
        long driversOnTrips = fleetStats.countDistinctDriversOnTrips(DashboardConstants.RUNNING_TRIP_STATUSES);

        return FleetStatsDto.builder()
                .totalVehicles(total)
                .activeVehicles(active)
                .fleetUtilization(percent(active, total))
                .vehiclesByStatus(statusCounts)
                .totalDrivers(drivers)
                .driversOnTrips(driversOnTrips)
                .driverUtilization(percent(driversOnTrips, drivers))
                .build();
    }

    private FinanceStatsDto financeStats(DateRange day, DateRange month, TripTotals tripsToday,
                                         TripTotals tripsThisMonth, long totalVehicles) {
        RevenueBreakdownDto todayRevenue = revenue(day, tripsToday.totalCost());
        RevenueBreakdownDto monthlyRevenue = revenue(month, tripsThisMonth.totalCost());

        BigDecimal monthlyOperating = financeStats.sumExpenses(month);
        BigDecimal monthlyBills = financeStats.sumSupplierBills(month);
        BigDecimal monthlyExpenses = MoneyUtil.add(monthlyOperating, monthlyBills);
        BigDecimal monthlyProfit = MoneyUtil.subtract(monthlyRevenue.getTotal(), monthlyExpenses);

        return FinanceStatsDto.builder()
                .currency(AppConstants.DEFAULT_CURRENCY)
                .todayRevenue(todayRevenue.getTotal())
                .monthlyRevenue(monthlyRevenue.getTotal())
                .todayRevenueBreakdown(todayRevenue)
                .monthlyRevenueBreakdown(monthlyRevenue)
                .todayExpenses(MoneyUtil.round(financeStats.sumExpenses(day)))
                .monthlyOperatingExpenses(MoneyUtil.round(monthlyOperating))
                .monthlySupplierBills(MoneyUtil.round(monthlyBills))
                .monthlyExpenses(monthlyExpenses)
                .monthlyProfit(monthlyProfit)
                .profitMargin(monthlyRevenue.getTotal().signum() > 0
                        ? MoneyUtil.percentage(monthlyProfit, monthlyRevenue.getTotal())
                        : zero())
                .revenuePerVehicle(MoneyUtil.divide(monthlyRevenue.getTotal(), BigDecimal.valueOf(totalVehicles)))
                .build();
    }

    /** PHP adds trips + invoices + customer payments + cash receipts + income. */
    private RevenueBreakdownDto revenue(DateRange period, BigDecimal tripRevenue) {
        BigDecimal trips = MoneyUtil.round(tripRevenue);
        BigDecimal invoices = MoneyUtil.round(financeStats.sumInvoices(period));
        BigDecimal payments = MoneyUtil.round(financeStats.sumCustomerPayments(period));
        BigDecimal cash = MoneyUtil.round(financeStats.sumCashReceipts(period));
        BigDecimal income = MoneyUtil.round(financeStats.sumIncome(period));
        BigDecimal total = MoneyUtil.round(trips.add(invoices).add(payments).add(cash).add(income));
        return RevenueBreakdownDto.builder()
                .trips(trips)
                .invoices(invoices)
                .customerPayments(payments)
                .cashReceipts(cash)
                .income(income)
                .total(total)
                .build();
    }

    private MaintenanceStatsDto maintenanceStats(LocalDate today) {
        return MaintenanceStatsDto.builder()
                .vehiclesDue(fleetStats.countVehiclesWithDocumentsExpiringBy(today.plusDays(DashboardConstants.EXPIRY_ALERT_DAYS)))
                .alertWindowDays(DashboardConstants.EXPIRY_ALERT_DAYS)
                .pendingRequests(operationsStats.countMaintenanceRequests(MaintenanceRequestStatus.PENDING))
                .inProgressRequests(operationsStats.countMaintenanceRequests(MaintenanceRequestStatus.IN_PROGRESS))
                .build();
    }

    private FuelStatsDto fuelStats(DateRange day, DateRange month, BigDecimal distanceThisMonth) {
        BigDecimal litersThisMonth = operationsStats.sumFuelLiters(month);
        return FuelStatsDto.builder()
                .consumedToday(MoneyUtil.round(operationsStats.sumFuelLiters(day)))
                .consumedThisMonth(MoneyUtil.round(litersThisMonth))
                // Litres per 100 km; 0 when there is no distance or no fuel (as in PHP).
                .efficiency(MoneyUtil.percentage(litersThisMonth, distanceThisMonth))
                .build();
    }

    private HrStatsDto hrStats(LocalDate today) {
        long employees = peopleStats.countActiveEmployees();
        long present = peopleStats.countEmployeesPresentOn(today);
        return HrStatsDto.builder()
                .totalEmployees(employees)
                .presentToday(present)
                .attendanceRate(percent(present, employees))
                .totalZktecoDevices(peopleStats.countZktecoDevices())
                .activeZktecoDevices(peopleStats.countActiveZktecoDevices())
                // PHP always showed 0 (payroll was never built there); this is the gross pay of this month's payroll runs.
                .monthlyPayroll(peopleStats.sumPayrollGross(DateRange.month(today)))
                .build();
    }

    private CustomerStatsDto customerStats(LocalDate today) {
        long newThisMonth = peopleStats.countCustomersCreated(DateRange.month(today));
        long newLastMonth = peopleStats.countCustomersCreated(DateRange.previousMonth(today));
        return CustomerStatsDto.builder()
                .totalCustomers(peopleStats.countCustomers())
                .newThisMonth(newThisMonth)
                .newLastMonth(newLastMonth)
                .growthRate(percent(newThisMonth - newLastMonth, newLastMonth))
                .build();
    }

    /** Inventory items; spare parts only when there are no inventory items (PHP fallback). */
    private InventoryStatsDto inventoryStats() {
        InventorySource source = InventorySource.INVENTORY_ITEMS;
        StockTotals totals = operationsStats.inventoryItemTotals();
        if (totals.items() == 0) {
            source = InventorySource.SPARE_PARTS;
            totals = operationsStats.sparePartTotals();
        }
        return InventoryStatsDto.builder()
                .source(source)
                .totalItems(totals.items())
                .lowStockItems(totals.lowStock())
                .outOfStockItems(totals.outOfStock())
                .stockValue(MoneyUtil.round(totals.value()))
                .build();
    }

    private BankingStatsDto bankingStats(DateRange day, DateRange month) {
        return BankingStatsDto.builder()
                .totalBankBalance(MoneyUtil.round(financeStats.sumActiveBankBalances()))
                .cashOnHand(MoneyUtil.round(financeStats.sumCashReceipts(month)))
                .todayBankTransactions(financeStats.countBankTransactions(day))
                .build();
    }

    private TrackingStatsDto trackingStats() {
        return TrackingStatsDto.builder()
                .totalDevices(trackingStats.countDevices())
                .onlineDevices(trackingStats.countOnlineDevices(DateUtil.now().minusMinutes(DashboardConstants.DEVICE_ONLINE_MINUTES)))
                .onlineWindowMinutes(DashboardConstants.DEVICE_ONLINE_MINUTES)
                .trackedVehicles(trackingStats.countTrackedVehicles())
                .activeFuelSensors(trackingStats.countFuelSensors(FuelSensorStatus.ACTIVE))
                .activeVehicleTrips(trackingStats.countVehicleTrips(VehicleTripStatus.ONGOING))
                .build();
    }

    // ---- Helpers -------------------------------------------------------------------------------------------------

    /** PHP: vehicles + customers + drivers + employees > 0 (drivers/employees counted even when none is active). */
    private boolean hasData(FleetStatsDto fleet, HrStatsDto hr, CustomerStatsDto customers) {
        if (fleet.getTotalVehicles() + customers.getTotalCustomers() + fleet.getTotalDrivers() + hr.getTotalEmployees() > 0) {
            return true;
        }
        return fleetStats.countDrivers() > 0 || peopleStats.countEmployees() > 0;
    }

    /** part / whole * 100 with 2 decimals; 0 when whole is 0. */
    private static BigDecimal percent(long part, long whole) {
        return MoneyUtil.percentage(BigDecimal.valueOf(part), BigDecimal.valueOf(whole));
    }

    private static BigDecimal zero() {
        return MoneyUtil.round(BigDecimal.ZERO);
    }
}
