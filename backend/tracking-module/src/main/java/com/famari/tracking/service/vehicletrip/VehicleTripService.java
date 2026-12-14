package com.famari.tracking.service.vehicletrip;

import com.famari.tracking.dto.vehicletrip.VehicleTripDetailResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripFilterDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripRequestDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripResponseDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Tracked vehicle trips (PHP VehicleTrackingController trips / storeTrip / showTrip / destroyTrip).
 */
public interface VehicleTripService {

    Page<VehicleTripResponseDto> search(VehicleTripFilterDto filter, Pageable pageable);

    /** Totals of the trips matching the filter (stat cards of the trips list). */
    VehicleTripSummaryDto summary(VehicleTripFilterDto filter);

    /** Trip with the vehicle's GPS route between its start and end (or now). */
    VehicleTripDetailResponseDto getDetail(Long id);

    VehicleTripResponseDto create(VehicleTripRequestDto request);

    void delete(Long id);
}
