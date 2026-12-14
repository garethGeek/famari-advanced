package com.famari.tracking.dto.report;

import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Summary tracking report (PHP VehicleTrackingController@reports, report_type=summary).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingSummaryReportDto {

    private LocalDate startDate;
    private LocalDate endDate;
    /** "Nov 08 - Dec 08, 2026". */
    private String dateRange;
    private VehicleTripSummaryDto stats;
    private List<VehicleSummaryRowDto> vehicleSummary;
    /** Null when no vehicle has an efficiency above 0. */
    private TopPerformerDto topEfficient;
    private TopPerformerDto mostActive;
    private TopPerformerDto longestDistance;
    private List<DailyActivityDto> dailyActivity;
}
