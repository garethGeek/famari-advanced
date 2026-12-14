package com.famari.customer.dto.order;

import com.famari.customer.enums.order.CustomerOrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Create or update a customer order (PHP CustomerController::storeOrder / ::updateOrder),
 * mapped to the real columns of the orders table.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerOrderRequestDto {

    @NotNull(message = "Customer is required")
    private Long customerId;

    /** Optional: generated (ORD-yyyyMMdd-0001) when blank. Must be unique. */
    @Size(max = 255, message = "Order number may not be longer than 255 characters")
    private String orderNumber;

    @NotBlank(message = "Pickup address is required")
    @Size(max = 255, message = "Pickup address may not be longer than 255 characters")
    private String pickupAddress;

    @NotBlank(message = "Delivery address is required")
    @Size(max = 255, message = "Delivery address may not be longer than 255 characters")
    private String deliveryAddress;

    @NotNull(message = "Pickup date is required")
    private LocalDateTime pickupDate;

    /** Optional; must be after pickupDate (PHP rule "after:order_date"), checked in the service. */
    private LocalDateTime deliveryDate;

    @DecimalMin(value = "0", message = "Weight may not be negative")
    @Digits(integer = 6, fraction = 2, message = "Weight may have at most 6 digits and 2 decimals")
    private BigDecimal weight;

    @NotBlank(message = "Cargo description is required")
    @Size(max = 5000, message = "Cargo description may not be longer than 5000 characters")
    private String cargoDescription;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0", message = "Amount may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Amount may have at most 8 digits and 2 decimals")
    private BigDecimal amount;

    /** Optional on create (defaults to PENDING); on update a null keeps the current status. */
    private CustomerOrderStatus status;

    @Size(max = 5000, message = "Notes may not be longer than 5000 characters")
    private String notes;
}
