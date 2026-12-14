package com.famari.tracking.service.report;

import com.famari.tracking.dto.report.TrackingFuelReportDto;
import com.famari.tracking.dto.report.TrackingSummaryReportDto;

import java.time.LocalDate;

/**
 * Tracking reports (PHP VehicleTrackingController@reports). Dates default to the last 30 days.
 */
public interface TrackingReportService {

    TrackingSummaryReportDto summary(LocalDate startDate, LocalDate endDate, Long vehicleId);

    TrackingFuelReportDto fuel(LocalDate startDate, LocalDate endDate, Long vehicleId);
}
