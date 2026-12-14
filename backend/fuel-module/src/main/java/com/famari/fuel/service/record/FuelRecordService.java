package com.famari.fuel.service.record;

import com.famari.fuel.dto.record.FuelRecordRequestDto;
import com.famari.fuel.dto.record.FuelRecordResponseDto;
import com.famari.fuel.dto.record.FuelRecordSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

/**
 * Fuel records (PHP FuelController record methods).
 */
public interface FuelRecordService {

    Page<FuelRecordResponseDto> search(String search, Long vehicleId, Long driverId, String fuelType,
                                       LocalDate dateFrom, LocalDate dateTo, Pageable pageable);

    /** Totals of the summary cards (all records). */
    FuelRecordSummaryDto summary();

    FuelRecordResponseDto getById(Long id);

    /** Total cost = liters x price per liter. */
    FuelRecordResponseDto create(FuelRecordRequestDto request);

    FuelRecordResponseDto update(Long id, FuelRecordRequestDto request);

    void delete(Long id);
}
