package com.famari.fuel.serviceimpl.station;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.fleet.util.SortGuard;
import com.famari.fuel.constants.FuelConstants;
import com.famari.fuel.dto.station.FuelStationRequestDto;
import com.famari.fuel.dto.station.FuelStationResponseDto;
import com.famari.fuel.dto.station.FuelStationSummaryDto;
import com.famari.fuel.entity.station.FuelStation;
import com.famari.fuel.mapper.station.FuelStationMapper;
import com.famari.fuel.repository.station.FuelStationRepository;
import com.famari.fuel.service.station.FuelStationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FuelStationServiceImpl implements FuelStationService {

    private static final String FUEL_STATION = "FuelStation";

    private final FuelStationRepository fuelStationRepository;
    private final FuelStationMapper fuelStationMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<FuelStationResponseDto> search(String search, Boolean active, String brand, String city,
                                               Pageable pageable) {
        Specification<FuelStation> spec = Specification
                .where(SpecificationUtil.<FuelStation>search(search, "name", "brand", "address", "city", "state"))
                .and(SpecificationUtil.isTrue("isActive", active))
                .and(equalsIgnoreCase("brand", brand))
                .and(equalsIgnoreCase("city", city));
        Pageable safe = SortGuard.restrict(pageable, FuelConstants.FUEL_STATION_SORT_FIELDS, "name");
        return fuelStationRepository.findAll(spec, safe).map(fuelStationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FuelStationSummaryDto summary() {
        return FuelStationSummaryDto.builder()
                .totalStations(fuelStationRepository.countByIsActiveTrue())
                .averageDieselPrice(price(fuelStationRepository.averageDieselPrice()))
                .averagePetrolPrice(price(fuelStationRepository.averagePetrolPrice()))
                .brands(fuelStationRepository.countDistinctActiveBrands())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup() {
        return fuelStationRepository.findByIsActiveTrue(Sort.by("name")).stream()
                .map(fuelStationMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FuelStationResponseDto getById(Long id) {
        return fuelStationMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public FuelStationResponseDto create(FuelStationRequestDto request) {
        FuelStation station = new FuelStation();
        station.setIsActive(true);
        fuelStationMapper.apply(request, station);
        fuelStationRepository.save(station);
        auditTrail.log("fuel_station.created", FUEL_STATION, station.getId(), auditDetails(station));
        return fuelStationMapper.toDto(station);
    }

    @Override
    @Transactional
    public FuelStationResponseDto update(Long id, FuelStationRequestDto request) {
        FuelStation station = find(id);
        Map<String, Object> before = auditDetails(station);
        fuelStationMapper.apply(request, station);
        fuelStationRepository.save(station);
        auditTrail.logChange("fuel_station.updated", FUEL_STATION, station.getId(), before, auditDetails(station));
        return fuelStationMapper.toDto(station);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FuelStation station = find(id);
        auditTrail.log("fuel_station.deleted", FUEL_STATION, station.getId(), auditDetails(station));
        fuelStationRepository.delete(station);
    }

    private FuelStation find(Long id) {
        return fuelStationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fuel station", id));
    }

    private static Specification<FuelStation> equalsIgnoreCase(String field, String value) {
        return (root, query, cb) -> {
            if (StringUtil.isBlank(value)) {
                return null;
            }
            return cb.equal(cb.lower(root.get(field)), value.trim().toLowerCase(Locale.ROOT));
        };
    }

    private static BigDecimal price(Double average) {
        return average == null
                ? BigDecimal.ZERO.setScale(3)
                : BigDecimal.valueOf(average).setScale(3, RoundingMode.HALF_UP);
    }

    private Map<String, Object> auditDetails(FuelStation station) {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("name", station.getName());
        details.put("brand", station.getBrand());
        details.put("city", station.getCity());
        details.put("is_active", station.getIsActive());
        details.put("current_diesel_price", station.getCurrentDieselPrice());
        details.put("current_petrol_price", station.getCurrentPetrolPrice());
        return details;
    }
}
