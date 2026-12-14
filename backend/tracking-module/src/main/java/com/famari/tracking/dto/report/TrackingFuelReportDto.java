package com.famari.tracking.dto.report;

import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Fuel analysis report (PHP VehicleTrackingController@reports, report_type=fuel).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingFuelReportDto {

    private LocalDate startDate;
    private LocalDate endDate;
    /** "Nov 08 - Dec 08, 2026". */
    private String dateRange;
    /** Currency of the cost figures (app.tracking.fuel-price-currency). */
    private String currency;
    private VehicleTripSummaryDto stats;
    private List<FuelReportRowDto> fuelData;
    private List<FuelAlertDto> fuelAlerts;
    private List<DailyActivityDto> dailyFuelConsumption;
    private List<MonthlyCostDto> monthlyCosts;
    private List<FuelTypeConsumptionDto> fuelTypeDistribution;
}
