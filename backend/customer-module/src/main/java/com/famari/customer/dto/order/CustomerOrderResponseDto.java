package com.famari.customer.dto.order;

import com.famari.customer.enums.order.CustomerOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrderResponseDto {

    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private String pickupAddress;
    private String deliveryAddress;
    private LocalDateTime pickupDate;
    private LocalDateTime deliveryDate;
    private BigDecimal weight;
    private String cargoDescription;
    private BigDecimal amount;
    private CustomerOrderStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
