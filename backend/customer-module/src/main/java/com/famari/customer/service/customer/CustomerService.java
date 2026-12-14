package com.famari.customer.service.customer;

import com.famari.common.dto.LookupDto;
import com.famari.customer.dto.customer.CustomerRequestDto;
import com.famari.customer.dto.customer.CustomerResponseDto;
import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Customers (PHP CustomerController index/store/show/update/destroy).
 */
public interface CustomerService {

    Page<CustomerResponseDto> search(String search, CustomerType type, CustomerStatus status, Pageable pageable);

    /** Customers for dropdowns, sorted by name; optional status filter (PHP used Customer::all()). */
    List<LookupDto> lookup(String search, CustomerStatus status);

    /** Customer with the number of orders. */
    CustomerResponseDto getById(Long id);

    /** Email must be unique; status defaults to ACTIVE. */
    CustomerResponseDto create(CustomerRequestDto request);

    CustomerResponseDto update(Long id, CustomerRequestDto request);

    /** Blocked while the customer still has orders or trips (set the customer inactive instead). */
    void delete(Long id);
}
