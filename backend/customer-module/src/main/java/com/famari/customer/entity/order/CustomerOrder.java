package com.famari.customer.entity.order;

import com.famari.common.entity.BaseEntity;
import com.famari.customer.entity.customer.Customer;
import com.famari.customer.enums.order.CustomerOrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "orders" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "orders",
    indexes = {
        @Index(name = "orders_customer_id_foreign", columnList = "customer_id")
    })
public class CustomerOrder extends BaseEntity {

    @Column(name = "order_number", nullable = false, unique = true, length = 255)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "pickup_address", nullable = false, length = 255)
    private String pickupAddress;

    @Column(name = "delivery_address", nullable = false, length = 255)
    private String deliveryAddress;

    @Column(name = "pickup_date", nullable = false)
    private LocalDateTime pickupDate;

    @Column(name = "delivery_date")
    private LocalDateTime deliveryDate;

    @Column(name = "weight", precision = 8, scale = 2)
    private BigDecimal weight;

    @Column(name = "cargo_description", columnDefinition = "TEXT")
    private String cargoDescription;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CustomerOrderStatus status = CustomerOrderStatus.PENDING;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
