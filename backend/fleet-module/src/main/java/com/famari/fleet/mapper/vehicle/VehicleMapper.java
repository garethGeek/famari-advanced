package com.famari.fleet.mapper.vehicle;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.StringUtil;
import com.famari.fleet.dto.vehicle.TrailerRequestDto;
import com.famari.fleet.dto.vehicle.VehicleRequestDto;
import com.famari.fleet.dto.vehicle.VehicleResponseDto;
import com.famari.fleet.dto.vehicle.VehicleStatisticsDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.enums.vehicle.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Vehicle entity <-> DTOs.
 */
@Component
public class VehicleMapper {

    public VehicleResponseDto toDto(Vehicle vehicle) {
        return toDto(vehicle, null);
    }

    public VehicleResponseDto toDto(Vehicle vehicle, VehicleStatisticsDto statistics) {
        return VehicleResponseDto.builder()
                .id(vehicle.getId())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .fullName(fullName(vehicle))
                .registrationNumber(vehicle.getRegistrationNumber())
                .chassisNumber(vehicle.getChassisNumber())
                .fuelType(vehicle.getFuelType())
                .type(vehicle.getType())
                .capacity(vehicle.getCapacity())
                .status(vehicle.getStatus())
                .currentMileage(vehicle.getCurrentMileage())
                .color(vehicle.getColor())
                .engineNumber(vehicle.getEngineNumber())
                .purchasePrice(vehicle.getPurchasePrice())
                .purchaseDate(vehicle.getPurchaseDate())
                .insuranceProvider(vehicle.getInsuranceProvider())
                .insurancePolicyNumber(vehicle.getInsurancePolicyNumber())
                .insuranceExpiry(vehicle.getInsuranceExpiry())
                .registrationExpiry(vehicle.getRegistrationExpiry())
                .fitnessExpiry(vehicle.getFitnessExpiry())
                .notes(vehicle.getNotes())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .statistics(statistics)
                .build();
    }

    /** name = "REG - Make Model" (as in the PHP fuel record vehicle dropdown), code = registration number. */
    public LookupDto toLookup(Vehicle vehicle) {
        return new LookupDto(vehicle.getId(),
                vehicle.getRegistrationNumber() + " - " + vehicle.getMake() + " " + vehicle.getModel(),
                vehicle.getRegistrationNumber());
    }

    /** Copies the request onto a new or existing vehicle. */
    public void apply(VehicleRequestDto request, Vehicle vehicle) {
        vehicle.setMake(request.getMake().trim());
        vehicle.setModel(request.getModel().trim());
        vehicle.setYear(request.getYear());
        vehicle.setRegistrationNumber(request.getRegistrationNumber().trim());
        vehicle.setChassisNumber(request.getChassisNumber().trim());
        vehicle.setFuelType(request.getFuelType());
        vehicle.setType(request.getType());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setStatus(request.getStatus());
        vehicle.setCurrentMileage(request.getCurrentMileage() != null ? request.getCurrentMileage() : BigDecimal.ZERO);
        vehicle.setColor(StringUtil.trimToNull(request.getColor()));
        vehicle.setEngineNumber(StringUtil.trimToNull(request.getEngineNumber()));
        vehicle.setPurchasePrice(request.getPurchasePrice());
        vehicle.setPurchaseDate(request.getPurchaseDate());
        vehicle.setInsuranceProvider(StringUtil.trimToNull(request.getInsuranceProvider()));
        vehicle.setInsurancePolicyNumber(StringUtil.trimToNull(request.getInsurancePolicyNumber()));
        vehicle.setInsuranceExpiry(request.getInsuranceExpiry());
        vehicle.setRegistrationExpiry(request.getRegistrationExpiry());
        vehicle.setFitnessExpiry(request.getFitnessExpiry());
        vehicle.setNotes(StringUtil.trimToNull(request.getNotes()));
    }

    /** A trailer is a vehicle of type TRAILER with fuel type DIESEL and mileage 0 (PHP storeVehicle). */
    public Vehicle toTrailer(TrailerRequestDto request) {
        Vehicle trailer = new Vehicle();
        trailer.setMake(request.getMake().trim());
        trailer.setModel(request.getModel().trim());
        trailer.setYear(request.getYear());
        trailer.setRegistrationNumber(request.getRegistrationNumber().trim());
        trailer.setChassisNumber(request.getChassisNumber().trim());
        trailer.setFuelType(VehicleFuelType.DIESEL);
        trailer.setType(VehicleType.TRAILER);
        trailer.setCapacity(request.getCapacity());
        trailer.setStatus(request.getStatus());
        trailer.setCurrentMileage(BigDecimal.ZERO);
        trailer.setColor(StringUtil.trimToNull(request.getColor()));
        trailer.setPurchasePrice(request.getPurchasePrice());
        trailer.setPurchaseDate(request.getPurchaseDate());
        trailer.setInsuranceProvider(StringUtil.trimToNull(request.getInsuranceProvider()));
        trailer.setInsuranceExpiry(request.getInsuranceExpiry());
        trailer.setRegistrationExpiry(request.getRegistrationExpiry());
        trailer.setFitnessExpiry(request.getFitnessExpiry());
        trailer.setNotes(StringUtil.trimToNull(request.getNotes()));
        return trailer;
    }

    private String fullName(Vehicle vehicle) {
        return vehicle.getMake() + " " + vehicle.getModel() + " (" + vehicle.getYear() + ")";
    }
}
