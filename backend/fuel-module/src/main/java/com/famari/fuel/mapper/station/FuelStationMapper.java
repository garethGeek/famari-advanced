package com.famari.fuel.mapper.station;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.StringUtil;
import com.famari.fuel.constants.FuelConstants;
import com.famari.fuel.dto.station.FuelStationRequestDto;
import com.famari.fuel.dto.station.FuelStationResponseDto;
import com.famari.fuel.entity.station.FuelStation;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * FuelStation entity <-> DTOs. services is a JSON array stored as text.
 */
@Slf4j
@Component
public class FuelStationMapper {

    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    public FuelStationResponseDto toDto(FuelStation station) {
        return FuelStationResponseDto.builder()
                .id(station.getId())
                .name(station.getName())
                .brand(station.getBrand())
                .address(station.getAddress())
                .city(station.getCity())
                .state(station.getState())
                .postalCode(station.getPostalCode())
                .fullAddress(fullAddress(station))
                .phone(station.getPhone())
                .latitude(station.getLatitude())
                .longitude(station.getLongitude())
                .active(Boolean.TRUE.equals(station.getIsActive()))
                .currentDieselPrice(station.getCurrentDieselPrice())
                .currentPetrolPrice(station.getCurrentPetrolPrice())
                .services(services(station))
                .notes(station.getNotes())
                .createdAt(station.getCreatedAt())
                .updatedAt(station.getUpdatedAt())
                .build();
    }

    /** name = station name, code = city. */
    public LookupDto toLookup(FuelStation station) {
        return new LookupDto(station.getId(), station.getName(), station.getCity());
    }

    public void apply(FuelStationRequestDto request, FuelStation station) {
        station.setName(request.getName().trim());
        station.setBrand(StringUtil.trimToNull(request.getBrand()));
        station.setAddress(request.getAddress().trim());
        station.setCity(request.getCity().trim());
        station.setState(StringUtil.trimToNull(request.getState()));
        station.setPostalCode(StringUtil.trimToNull(request.getPostalCode()));
        station.setPhone(StringUtil.trimToNull(request.getPhone()));
        station.setLatitude(coordinate(request.getLatitude()));
        station.setLongitude(coordinate(request.getLongitude()));
        station.setCurrentDieselPrice(request.getCurrentDieselPrice());
        station.setCurrentPetrolPrice(request.getCurrentPetrolPrice());
        List<String> services = request.getServices() == null ? List.of() : request.getServices().stream()
                .map(StringUtil::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        station.setServices(services.isEmpty() ? null : JsonUtil.toJson(services));
        station.setNotes(StringUtil.trimToNull(request.getNotes()));
        if (request.getActive() != null) {
            station.setIsActive(request.getActive());
        }
    }

    private List<String> services(FuelStation station) {
        if (StringUtil.isBlank(station.getServices())) {
            return List.of();
        }
        try {
            List<String> values = JsonUtil.fromJson(station.getServices(), STRING_LIST);
            return values == null ? List.of() : values;
        } catch (RuntimeException ex) {
            log.warn("Fuel station {} has unreadable services JSON: {}", station.getId(), ex.getMessage());
            return List.of();
        }
    }

    private static BigDecimal coordinate(BigDecimal value) {
        return value == null ? null : value.setScale(FuelConstants.COORDINATE_SCALE, RoundingMode.HALF_UP);
    }

    private static String fullAddress(FuelStation station) {
        StringBuilder sb = new StringBuilder(station.getAddress()).append(", ").append(station.getCity());
        if (StringUtil.hasText(station.getState())) {
            sb.append(", ").append(station.getState());
        }
        if (StringUtil.hasText(station.getPostalCode())) {
            sb.append(' ').append(station.getPostalCode());
        }
        return sb.toString();
    }
}
