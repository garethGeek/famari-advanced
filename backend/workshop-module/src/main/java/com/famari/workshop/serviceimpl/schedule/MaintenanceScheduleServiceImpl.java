package com.famari.workshop.serviceimpl.schedule;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.workshop.dto.schedule.MaintenanceScheduleCreateRequestDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleResponseDto;
import com.famari.workshop.dto.schedule.MaintenanceScheduleUpdateRequestDto;
import com.famari.workshop.entity.schedule.MaintenanceSchedule;
import com.famari.workshop.enums.schedule.MaintenanceSchedulePriority;
import com.famari.workshop.enums.schedule.MaintenanceScheduleStatus;
import com.famari.workshop.mapper.schedule.MaintenanceScheduleMapper;
import com.famari.workshop.repository.schedule.MaintenanceScheduleRepository;
import com.famari.workshop.service.schedule.MaintenanceScheduleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaintenanceScheduleServiceImpl implements MaintenanceScheduleService {

    private final MaintenanceScheduleRepository scheduleRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceScheduleMapper scheduleMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<MaintenanceScheduleResponseDto> search(String search, Long vehicleId, MaintenanceScheduleStatus status,
                                                       MaintenanceSchedulePriority priority, Pageable pageable) {
        Specification<MaintenanceSchedule> spec = Specification
                .where(SpecificationUtil.<MaintenanceSchedule>search(search, "scheduleType", "description", "assignedTo",
                        "vehicle.registrationNumber", "vehicle.make", "vehicle.model"))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("priority", priority));
        return scheduleRepository.findAll(spec, pageable).map(scheduleMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceScheduleResponseDto getById(Long id) {
        return scheduleMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public MaintenanceScheduleResponseDto create(MaintenanceScheduleCreateRequestDto request) {
        MaintenanceSchedule schedule = new MaintenanceSchedule();
        apply(schedule, request.getVehicleId(), request.getScheduleType(), request.getScheduledDate(),
                request.getDescription(), request.getEstimatedHours(), request.getAssignedTo());
        schedule.setPriority(request.getPriority() == null ? MaintenanceSchedulePriority.NORMAL : request.getPriority());
        schedule.setStatus(MaintenanceScheduleStatus.SCHEDULED);
        scheduleRepository.save(schedule);
        auditTrail.log("maintenance_schedule.created", "MaintenanceSchedule", schedule.getId(), summary(schedule));
        return scheduleMapper.toDto(schedule);
    }

    @Override
    @Transactional
    public MaintenanceScheduleResponseDto update(Long id, MaintenanceScheduleUpdateRequestDto request) {
        MaintenanceSchedule schedule = find(id);
        Map<String, Object> before = summary(schedule);
        apply(schedule, request.getVehicleId(), request.getScheduleType(), request.getScheduledDate(),
                request.getDescription(), request.getEstimatedHours(), request.getAssignedTo());
        schedule.setPriority(request.getPriority());
        schedule.setStatus(request.getStatus());
        scheduleRepository.save(schedule);
        auditTrail.logChange("maintenance_schedule.updated", "MaintenanceSchedule", schedule.getId(), before, summary(schedule));
        return scheduleMapper.toDto(schedule);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MaintenanceSchedule schedule = find(id);
        Map<String, Object> details = summary(schedule);
        scheduleRepository.delete(schedule);
        auditTrail.log("maintenance_schedule.deleted", "MaintenanceSchedule", id, details);
    }

    private MaintenanceSchedule find(Long id) {
        return scheduleRepository.findWithVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance schedule", id));
    }

    private void apply(MaintenanceSchedule schedule, Long vehicleId, String scheduleType, LocalDate scheduledDate,
                       String description, BigDecimal estimatedHours, String assignedTo) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        String type = scheduleType.trim();
        schedule.setVehicle(vehicle);
        schedule.setScheduleType(type);
        schedule.setScheduledDate(scheduledDate.atStartOfDay());
        schedule.setNextServiceDate(ServiceIntervals.nextServiceDate(type, scheduledDate.atStartOfDay()));
        schedule.setDescription(StringUtil.trimToNull(description));
        schedule.setEstimatedHours(estimatedHours);
        schedule.setAssignedTo(StringUtil.trimToNull(assignedTo));
    }

    private Map<String, Object> summary(MaintenanceSchedule schedule) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("vehicle_id", schedule.getVehicle() == null ? null : schedule.getVehicle().getId());
        map.put("schedule_type", schedule.getScheduleType());
        map.put("scheduled_date", schedule.getScheduledDate());
        map.put("next_service_date", schedule.getNextServiceDate());
        map.put("priority", schedule.getPriority());
        map.put("status", schedule.getStatus());
        return map;
    }
}
