package com.famari.trip.service.trip;

import com.famari.trip.dto.trip.TripCreateRequestDto;
import com.famari.trip.dto.trip.TripResponseDto;
import com.famari.trip.dto.trip.TripSaveResultDto;
import com.famari.trip.dto.trip.TripStatsResponseDto;
import com.famari.trip.dto.trip.TripUpdateRequestDto;
import com.famari.trip.enums.trip.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Trips (PHP TripController).
 */
public interface TripService {

    /** from/to filter the departure date. */
    Page<TripResponseDto> search(String search, TripStatus status, Long vehicleId, Long driverId, Long customerId,
                                 LocalDate from, LocalDate to, Pageable pageable);

    TripResponseDto getById(Long id);

    /** Creates a SCHEDULED trip and sends the assignment SMS to the driver and the customer. */
    TripSaveResultDto create(TripCreateRequestDto request);

    /** Updates the trip; a status change sends update/completion SMS to the driver and the customer. */
    TripSaveResultDto update(Long id, TripUpdateRequestDto request);

    void delete(Long id);

    /** Trips in progress (PHP TripController::tracking). */
    List<TripResponseDto> active();

    /** Counts per status and totals; customerId null = all trips. */
    TripStatsResponseDto stats(Long customerId);
}
