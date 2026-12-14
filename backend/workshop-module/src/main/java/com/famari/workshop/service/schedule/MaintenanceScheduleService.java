package com.famari.workshop.service.schedule;

import com.famari.workshop.dto.schedule.MaintenanceScheduleCreateRequestDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleResponseDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleUpdateRequestDto;
import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Planned maintenance (PHP WorkshopController::schedules / ::storeSchedule).
 */
public interface MaintenanceScheduleService {

    Page<MaintenanceScheduleResponseDto> search(String search, Long vehicleId, MaintenanceScheduleStatus status,
                                                MaintenanceSchedulePriority priority, Pageable pageable);

    MaintenanceScheduleResponseDto getById(Long id);

    MaintenanceScheduleResponseDto create(MaintenanceScheduleCreateRequestDto request);

    MaintenanceScheduleResponseDto update(Long id, MaintenanceScheduleUpdateRequestDto request);

    void delete(Long id);
}
