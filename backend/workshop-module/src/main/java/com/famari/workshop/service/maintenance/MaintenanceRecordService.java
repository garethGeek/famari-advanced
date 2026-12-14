package com.famari.workshop.service.maintenance;

import com.famari.workshop.dto.maintenance.MaintenanceRecordRequestDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordResponseDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordStatsDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Vehicle maintenance records (PHP WorkshopController maintenance actions).
 */
public interface MaintenanceRecordService {

    Page<MaintenanceRecordResponseDto> search(String search, Long vehicleId, String type,
                                              LocalDate from, LocalDate to, Pageable pageable);

    MaintenanceRecordStatsDto stats();

    /** Records whose next service date is today or later, soonest first. */
    List<MaintenanceRecordResponseDto> upcomingServices();

    MaintenanceRecordResponseDto getById(Long id);

    MaintenanceRecordResponseDto create(MaintenanceRecordRequestDto request);

    MaintenanceRecordResponseDto update(Long id, MaintenanceRecordRequestDto request);

    void delete(Long id);
}
