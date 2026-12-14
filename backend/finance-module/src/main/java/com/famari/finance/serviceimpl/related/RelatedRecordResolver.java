package com.famari.finance.serviceimpl.related;

import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import com.famari.customer.repository.customer.CustomerRepository;
import com.famari.customer.repository.order.CustomerOrderRepository;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.trip.entity.trip.Trip;
import com.famari.trip.repository.trip.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Loads the records a finance request points to by id (the PHP "exists:table,id" rules).
 * A null id returns null; an unknown id throws 404.
 */
@Component
@RequiredArgsConstructor
public class RelatedRecordResolver {

    private final CustomerRepository customerRepository;
    private final TripRepository tripRepository;
    private final CustomerOrderRepository orderRepository;
    private final VehicleRepository vehicleRepository;
    private final BankAccountRepository bankAccountRepository;

    public Customer customer(Long id) {
        return id == null ? null : customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    public Trip trip(Long id) {
        return id == null ? null : tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trip", id));
    }

    public CustomerOrder order(Long id) {
        return id == null ? null : orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    public Vehicle vehicle(Long id) {
        return id == null ? null : vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }

    public BankAccount bankAccount(Long id) {
        return id == null ? null : bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account", id));
    }
}
