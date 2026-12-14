package com.famari.trip.mapper.trip;

import com.famari.customer.entity.customer.Customer;
import com.famari.fleet.entity.driver.Driver;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.trip.dto.trip.TripResponseDto;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.enums.trip.TripStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Trip entity -> DTO. Call inside a transaction or with vehicle, driver and customer fetched.
 */
@Component
public class TripMapper {

    public TripResponseDto toDto(Trip trip) {
        Vehicle vehicle = trip.getVehicle();
        Driver driver = trip.getDriver();
        Customer customer = trip.getCustomer();
        return TripResponseDto.builder()
                .id(trip.getId())
                .tripNumber(tripNumber(trip.getId()))
                .vehicleId(vehicle == null ? null : vehicle.getId())
                .vehicleRegistrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .vehicleName(vehicle == null ? null : join(vehicle.getMake(), vehicle.getModel()))
                .driverId(driver == null ? null : driver.getId())
                .driverName(driverName(driver))
                .driverPhone(driver == null ? null : driver.getPhone())
                .driverLicenseNumber(driver == null ? null : driver.getLicenseNumber())
                .customerId(customer == null ? null : customer.getId())
                .customerName(customer == null ? null : customer.getName())
                .customerType(customer == null ? null : customer.getType())
                .customerPhone(customer == null ? null : customer.getPhone())
                .origin(trip.getOrigin())
                .destination(trip.getDestination())
                .route(trip.getOrigin() + " → " + trip.getDestination())
                .departureTime(trip.getDepartureTime())
                .arrivalTime(trip.getArrivalTime())
                .distance(trip.getDistance())
                .fuelCost(trip.getFuelCost())
                .totalCost(trip.getTotalCost())
                .cargoWeight(trip.getCargoWeight())
                .status(trip.getStatus())
                .notes(trip.getNotes())
                .overdue(isOverdue(trip))
                .createdAt(trip.getCreatedAt())
                .createdBy(trip.getCreatedBy())
                .updatedAt(trip.getUpdatedAt())
                .updatedBy(trip.getUpdatedBy())
                .build();
    }

    /** "First Last" of the driver, or null. */
    public String driverName(Driver driver) {
        return driver == null ? null : join(driver.getFirstName(), driver.getLastName());
    }

    /** TRP-000001. */
    public String tripNumber(Long id) {
        return id == null ? null : "TRP-" + String.format("%06d", id);
    }

    private boolean isOverdue(Trip trip) {
        return trip.getArrivalTime() != null
                && trip.getArrivalTime().isBefore(LocalDateTime.now())
                && trip.getStatus() != TripStatus.COMPLETED
                && trip.getStatus() != TripStatus.CANCELLED;
    }

    private String join(String first, String second) {
        String a = first == null ? "" : first.trim();
        String b = second == null ? "" : second.trim();
        String joined = (a + " " + b).trim();
        return joined.isEmpty() ? null : joined;
    }
}
