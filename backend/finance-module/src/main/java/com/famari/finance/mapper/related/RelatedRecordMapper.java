package com.famari.finance.mapper.related;

import com.famari.accounting.entity.bank.BankAccount;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.finance.dto.related.BankAccountSummaryDto;
import com.famari.finance.dto.related.CustomerSummaryDto;
import com.famari.finance.dto.related.OrderSummaryDto;
import com.famari.finance.dto.related.TripSummaryDto;
import com.famari.finance.dto.related.VehicleSummaryDto;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.trip.entity.trip.Trip;
import org.springframework.stereotype.Component;

/**
 * Related records (customer, trip, order, vehicle, bank account) -> small summary DTOs.
 * Every method is null-safe. Call inside a transaction (the relations are lazy).
 */
@Component
public class RelatedRecordMapper {

    public CustomerSummaryDto toCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
        return CustomerSummaryDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .city(customer.getCity())
                .postalCode(customer.getPostalCode())
                .country(customer.getCountry())
                .build();
    }

    public TripSummaryDto toTrip(Trip trip) {
        if (trip == null) {
            return null;
        }
        return TripSummaryDto.builder()
                .id(trip.getId())
                .label(tripLabel(trip))
                .origin(trip.getOrigin())
                .destination(trip.getDestination())
                .departureTime(trip.getDepartureTime())
                .status(trip.getStatus())
                .build();
    }

    public OrderSummaryDto toOrder(CustomerOrder order) {
        if (order == null) {
            return null;
        }
        return OrderSummaryDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber() != null ? order.getOrderNumber() : "Order #" + order.getId())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public VehicleSummaryDto toVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }
        return VehicleSummaryDto.builder()
                .id(vehicle.getId())
                .label(vehicleLabel(vehicle))
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .registrationNumber(vehicle.getRegistrationNumber())
                .year(vehicle.getYear())
                .type(vehicle.getType())
                .status(vehicle.getStatus())
                .currentMileage(vehicle.getCurrentMileage())
                .build();
    }

    public BankAccountSummaryDto toBankAccount(BankAccount account) {
        if (account == null) {
            return null;
        }
        return BankAccountSummaryDto.builder()
                .id(account.getId())
                .accountName(account.getAccountName())
                .accountNumber(account.getAccountNumber())
                .bankName(account.getBankName())
                .build();
    }

    /** "Trip #12 - Dar es Salaam → Arusha" (the trips table has no trip number). */
    public static String tripLabel(Trip trip) {
        StringBuilder sb = new StringBuilder("Trip #").append(trip.getId());
        if (trip.getOrigin() != null || trip.getDestination() != null) {
            sb.append(" - ")
                    .append(trip.getOrigin() != null ? trip.getOrigin() : "N/A")
                    .append(" → ")
                    .append(trip.getDestination() != null ? trip.getDestination() : "N/A");
        }
        return sb.toString();
    }

    /** "Toyota Hilux - T123 ABC". */
    public static String vehicleLabel(Vehicle vehicle) {
        String name = ((vehicle.getMake() != null ? vehicle.getMake() : "") + " "
                + (vehicle.getModel() != null ? vehicle.getModel() : "")).trim();
        if (vehicle.getRegistrationNumber() == null) {
            return name;
        }
        return name.isEmpty() ? vehicle.getRegistrationNumber() : name + " - " + vehicle.getRegistrationNumber();
    }
}
