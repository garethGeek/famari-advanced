package com.famari.fuel.serviceimpl.record;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.driver.DriverRepository;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.fleet.util.SortGuard;
import com.famari.fuel.constants.FuelConstants;
import com.famari.fuel.dto.record.FuelRecordRequestDto;
import com.famari.fuel.dto.record.FuelRecordResponseDto;
import com.famari.fuel.dto.record.FuelRecordSummaryDto;
import com.famari.fuel.entity.record.FuelRecord;
import com.famari.fuel.mapper.record.FuelRecordMapper;
import com.famari.fuel.repository.record.FuelRecordRepository;
import com.famari.fuel.service.record.FuelRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FuelRecordServiceImpl implements FuelRecordService {

    private static final String FUEL_RECORD = "FuelRecord";

    private final FuelRecordRepository fuelRecordRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final FuelRecordMapper fuelRecordMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<FuelRecordResponseDto> search(String search, Long vehicleId, Long driverId, String fuelType,
                                              LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new BadRequestException("The start date must be on or before the end date");
        }
        Specification<FuelRecord> spec = Specification
                .where(SpecificationUtil.<FuelRecord>search(search, "vehicle.registrationNumber", "vehicle.make",
                        "vehicle.model", "driver.firstName", "driver.lastName", "fuelStation"))
                .and(SpecificationUtil.equal("vehicle.id", vehicleId))
                .and(SpecificationUtil.equal("driver.id", driverId))
                .and(SpecificationUtil.equal("fuelType", normalizeFuelType(fuelType)))
                .and(SpecificationUtil.dateBetween("fuelDate", dateFrom, dateTo));
        Pageable safe = SortGuard.restrict(pageable, FuelConstants.FUEL_RECORD_SORT_FIELDS, "fuelDate");
        return fuelRecordRepository.findAll(spec, safe).map(fuelRecordMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FuelRecordSummaryDto summary() {
        LocalDate monthStart = DateUtil.startOfMonth(DateUtil.today());
        Double average = fuelRecordRepository.averagePricePerLiter();
        return FuelRecordSummaryDto.builder()
                .totalCost(fuelRecordRepository.sumTotalCost())
                .totalLiters(fuelRecordRepository.sumLiters())
                .monthlyTotal(fuelRecordRepository.sumTotalCostSince(monthStart))
                .monthStart(monthStart)
                .averagePricePerLiter(average == null
                        ? BigDecimal.ZERO.setScale(2)
                        : BigDecimal.valueOf(average).setScale(2, RoundingMode.HALF_UP))
                .totalRecords(fuelRecordRepository.count())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public FuelRecordResponseDto getById(Long id) {
        return fuelRecordMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public FuelRecordResponseDto create(FuelRecordRequestDto request) {
        FuelRecord record = new FuelRecord();
        apply(request, record);
        fuelRecordRepository.save(record);
        auditTrail.log("fuel_record.created", FUEL_RECORD, record.getId(), auditDetails(record));
        return fuelRecordMapper.toDto(record);
    }

    @Override
    @Transactional
    public FuelRecordResponseDto update(Long id, FuelRecordRequestDto request) {
        FuelRecord record = find(id);
        Map<String, Object> before = auditDetails(record);
        apply(request, record);
        fuelRecordRepository.save(record);
        auditTrail.logChange("fuel_record.updated", FUEL_RECORD, record.getId(), before, auditDetails(record));
        return fuelRecordMapper.toDto(record);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FuelRecord record = find(id);
        auditTrail.log("fuel_record.deleted", FUEL_RECORD, record.getId(), auditDetails(record));
        fuelRecordRepository.delete(record);
    }

    private FuelRecord find(Long id) {
        return fuelRecordRepository.findWithRelationsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fuel record", id));
    }

    private void apply(FuelRecordRequestDto request, FuelRecord record) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new BadRequestException("The selected vehicle does not exist"));
        Driver driver = null;
        if (request.getDriverId() != null) {
            driver = driverRepository.findById(request.getDriverId())
                    .orElseThrow(() -> new BadRequestException("The selected driver does not exist"));
        }
        record.setVehicle(vehicle);
        record.setDriver(driver);
        record.setFuelType(normalizeFuelType(request.getFuelType()));
        record.setFuelDate(request.getFuelDate());
        record.setLiters(request.getLiters());
        record.setPricePerLiter(request.getPricePerLiter());
        record.setTotalCost(totalCost(request.getLiters(), request.getPricePerLiter()));
        record.setOdometerReading(request.getOdometerReading());
        record.setFuelStation(StringUtil.trimToNull(request.getFuelStation()));
        record.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /** PHP: total_cost = liters * price_per_liter (integers). */
    private static Integer totalCost(int liters, int pricePerLiter) {
        try {
            return Math.multiplyExact(liters, pricePerLiter);
        } catch (ArithmeticException ex) {
            throw new BadRequestException("The total cost (liters x price per liter) is too large");
        }
    }

    private static String normalizeFuelType(String fuelType) {
        String value = StringUtil.trimToNull(fuelType);
        return value == null ? null : value.toLowerCase(Locale.ROOT);
    }

    private Map<String, Object> auditDetails(FuelRecord record) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("vehicle_id", record.getVehicle() != null ? record.getVehicle().getId() : null);
        details.put("driver_id", record.getDriver() != null ? record.getDriver().getId() : null);
        details.put("fuel_date", record.getFuelDate());
        details.put("fuel_type", record.getFuelType());
        details.put("liters", record.getLiters());
        details.put("price_per_liter", record.getPricePerLiter());
        details.put("total_cost", record.getTotalCost());
        return details;
    }
}
