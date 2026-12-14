package com.famari.workshop.serviceimpl.maintenance;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.workshop.dto.maintenance.MaintenanceRecordRequestDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordResponseDto;
import com.famari.workshop.dto.maintenance.MaintenanceRecordStatsDto;
import com.famari.workshop.entity.maintenance.MaintenanceRecord;
import com.famari.workshop.mapper.maintenance.MaintenanceRecordMapper;
import com.famari.workshop.repository.maintenance.MaintenanceRecordRepository;
import com.famari.workshop.service.maintenance.MaintenanceRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaintenanceRecordServiceImpl implements MaintenanceRecordService {

    /** Window of the "Upcoming" summary card (PHP: next 30 days). */
    private static final int UPCOMING_DAYS = 30;

    private final MaintenanceRecordRepository recordRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceRecordMapper recordMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<MaintenanceRecordResponseDto> search(String search, Long vehicleId, String type,
                                                     LocalDate from, LocalDate to, Pageable pageable) {
        Specification<MaintenanceRecord> spec = Specification
                .where(SpecificationUtil.<MaintenanceRecord>search(search, "description", "type", "serviceProvider",
                        "vehicle.registrationNumber", "vehicle.make", "vehicle.model"))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("type", StringUtil.trimToNull(type)))
                .and(SpecificationUtil.dateBetween("serviceDate", from, to));
        return recordRepository.findAll(spec, pageable).map(recordMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRecordStatsDto stats() {
        LocalDate today = DateUtil.today();
        return MaintenanceRecordStatsDto.builder()
                .totalRecords(recordRepository.count())
                .totalCost(MoneyUtil.round(recordRepository.sumCost()))
                .thisMonth(recordRepository.countByServiceDateGreaterThanEqual(DateUtil.startOfMonth(today)))
                .upcoming(recordRepository.countByNextServiceDateBetween(today, today.plusDays(UPCOMING_DAYS)))
                .overdue(recordRepository.countByNextServiceDateBefore(today))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRecordResponseDto> upcomingServices() {
        return recordRepository.findByNextServiceDateGreaterThanEqualOrderByNextServiceDateAsc(DateUtil.today()).stream()
                .map(recordMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRecordResponseDto getById(Long id) {
        return recordMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public MaintenanceRecordResponseDto create(MaintenanceRecordRequestDto request) {
        MaintenanceRecord record = new MaintenanceRecord();
        apply(record, request);
        recordRepository.save(record);
        auditTrail.log("maintenance_record.created", "MaintenanceRecord", record.getId(), summary(record));
        return recordMapper.toDto(record);
    }

    @Override
    @Transactional
    public MaintenanceRecordResponseDto update(Long id, MaintenanceRecordRequestDto request) {
        MaintenanceRecord record = find(id);
        Map<String, Object> before = summary(record);
        apply(record, request);
        recordRepository.save(record);
        auditTrail.logChange("maintenance_record.updated", "MaintenanceRecord", record.getId(), before, summary(record));
        return recordMapper.toDto(record);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        MaintenanceRecord record = find(id);
        Map<String, Object> details = summary(record);
        recordRepository.delete(record);
        auditTrail.log("maintenance_record.deleted", "MaintenanceRecord", id, details);
    }

    private MaintenanceRecord find(Long id) {
        return recordRepository.findWithVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record", id));
    }

    private void apply(MaintenanceRecord record, MaintenanceRecordRequestDto request) {
        if (request.getNextServiceDate() != null && !request.getNextServiceDate().isAfter(request.getServiceDate())) {
            throw new BadRequestException("The next service date must be a date after the service date.");
        }
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist."));
        record.setVehicle(vehicle);
        record.setType(request.getType().trim());
        record.setDescription(request.getDescription().trim());
        record.setCost(MoneyUtil.round(request.getCost()));
        record.setServiceDate(request.getServiceDate());
        record.setNextServiceDate(request.getNextServiceDate());
        record.setMileage(request.getMileage());
        record.setServiceProvider(StringUtil.trimToNull(request.getServiceProvider()));
    }

    private Map<String, Object> summary(MaintenanceRecord record) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("vehicle_id", record.getVehicle() == null ? null : record.getVehicle().getId());
        map.put("type", record.getType());
        map.put("service_date", record.getServiceDate());
        map.put("cost", record.getCost());
        map.put("next_service_date", record.getNextServiceDate());
        return map;
    }
}
