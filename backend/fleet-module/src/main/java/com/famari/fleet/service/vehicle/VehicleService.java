package com.famari.fleet.service.vehicle;

import com.famari.common.dto.LookupDto;
import com.famari.fleet.dto.vehicle.VehicleCreateRequestDto;
import com.famari.fleet.dto.vehicle.VehicleRequestDto;
import com.famari.fleet.dto.vehicle.VehicleResponseDto;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleStatus;
import com.famari.fleet.enums.vehicle.VehicleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Fleet vehicles (PHP FleetController vehicle methods).
 */
public interface VehicleService {

    Page<VehicleResponseDto> search(String search, VehicleStatus status, VehicleType type, VehicleFuelType fuelType,
                                    Pageable pageable);

    /** Dropdown items, optionally only one status / type. */
    List<LookupDto> lookup(VehicleStatus status, VehicleType type);

    /** Vehicle with its statistics (age, trips, fuel used, maintenance records). */
    VehicleResponseDto getById(Long id);

    /** Creates the vehicle and, when requested, a trailer as a second vehicle. Returns the main vehicle. */
    VehicleResponseDto create(VehicleCreateRequestDto request);

    VehicleResponseDto update(Long id, VehicleRequestDto request);

    /** Refused while the vehicle still has trips or fuel records. */
    void delete(Long id);
}
