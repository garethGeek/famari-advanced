package com.famari.fuel.mapper.record;

import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fuel.dto.record.FuelRecordResponseDto;
import com.famari.fuel.entity.record.FuelRecord;
import org.springframework.stereotype.Component;

/**
 * FuelRecord entity -> DTO. Call inside a transaction (vehicle and driver are lazy).
 */
@Component
public class FuelRecordMapper {

    public FuelRecordResponseDto toDto(FuelRecord record) {
        Vehicle vehicle = record.getVehicle();
        Driver driver = record.getDriver();
        FuelRecordResponseDto.FuelRecordResponseDtoBuilder builder = FuelRecordResponseDto.builder()
                .id(record.getId())
                .fuelType(record.getFuelType())
                .fuelDate(record.getFuelDate())
                .liters(record.getLiters())
                .pricePerLiter(record.getPricePerLiter())
                .totalCost(record.getTotalCost())
                .odometerReading(record.getOdometerReading())
                .fuelStation(record.getFuelStation())
                .notes(record.getNotes())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt());
        if (vehicle != null) {
            builder.vehicleId(vehicle.getId())
                    .vehicleRegistrationNumber(vehicle.getRegistrationNumber())
                    .vehicleName(vehicle.getMake() + " " + vehicle.getModel());
        }
        if (driver != null) {
            builder.driverId(driver.getId())
                    .driverName((driver.getFirstName() + " " + driver.getLastName()).trim());
        }
        return builder.build();
    }
}
