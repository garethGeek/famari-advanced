package com.famari.customer.service.order;

import com.famari.customer.dto.order.CustomerOrderRequestDto;
import com.famari.customer.dto.order.CustomerOrderResponseDto;
import com.famari.customer.enums.order.CustomerOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Customer orders (PHP CustomerController orders/storeOrder/showOrder/updateOrder/destroyOrder/orderTracking).
 */
public interface CustomerOrderService {

    Page<CustomerOrderResponseDto> search(String search, CustomerOrderStatus status, Long customerId,
                                          LocalDate pickupFrom, LocalDate pickupTo, Pageable pageable);

    CustomerOrderResponseDto getById(Long id);

    /** Order number generated when blank; status defaults to PENDING. */
    CustomerOrderResponseDto create(CustomerOrderRequestDto request);

    CustomerOrderResponseDto update(Long id, CustomerOrderRequestDto request);

    void delete(Long id);

    /** Orders being worked on (CONFIRMED, IN_PROGRESS), by pickup date (PHP orderTracking). */
    List<CustomerOrderResponseDto> active();
}
