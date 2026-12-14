package com.famari.customer.mapper.order;

import com.famari.customer.dto.order.CustomerOrderResponseDto;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.entity.order.CustomerOrder;
import org.springframework.stereotype.Component;

/**
 * CustomerOrder entity -> DTO. Call inside a transaction or with the customer fetched (lazy relation).
 */
@Component
public class CustomerOrderMapper {

    public CustomerOrderResponseDto toDto(CustomerOrder order) {
        Customer customer = order.getCustomer();
        return CustomerOrderResponseDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(customer == null ? null : customer.getId())
                .customerName(customer == null ? null : customer.getName())
                .customerPhone(customer == null ? null : customer.getPhone())
                .pickupAddress(order.getPickupAddress())
                .deliveryAddress(order.getDeliveryAddress())
                .pickupDate(order.getPickupDate())
                .deliveryDate(order.getDeliveryDate())
                .weight(order.getWeight())
                .cargoDescription(order.getCargoDescription())
                .amount(order.getAmount())
                .status(order.getStatus())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .createdBy(order.getCreatedBy())
                .updatedAt(order.getUpdatedAt())
                .updatedBy(order.getUpdatedBy())
                .build();
    }
}
