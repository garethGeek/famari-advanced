package com.famari.fuel.service.station;

import com.famari.common.dto.LookupDto;
import com.famari.fuel.dto.station.FuelStationRequestDto;
import com.famari.fuel.dto.station.FuelStationResponseDto;
import com.famari.fuel.dto.station.FuelStationSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Fuel stations (PHP FuelController station methods).
 */
public interface FuelStationService {

    /** @param active true = active stations only (the PHP list), false = inactive only, null = all */
    Page<FuelStationResponseDto> search(String search, Boolean active, String brand, String city, Pageable pageable);

    /** Summary cards over the active stations. */
    FuelStationSummaryDto summary();

    /** Active stations for dropdowns. */
    List<LookupDto> lookup();

    FuelStationResponseDto getById(Long id);

    FuelStationResponseDto create(FuelStationRequestDto request);

    FuelStationResponseDto update(Long id, FuelStationRequestDto request);

    void delete(Long id);
}
