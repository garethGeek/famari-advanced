package com.famari.tracking.dto.vehicletrip;

import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Filters of the trips list (PHP VehicleTrackingController@trips query string).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleTripFilterDto {

    /** Matches start/end address or vehicle registration number. */
    private String search;
    private Long vehicleId;
    /** Employee id. */
    private Long driverId;
    /** Trips starting on or after this day. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    /** Trips starting on or before this day. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    private VehicleTripStatus status;
}
