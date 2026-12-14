package com.famari.customer.entity.customer;

import com.famari.common.entity.BaseEntity;
import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "customers" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "phone", length = 255)
    private String phone;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private CustomerType type = CustomerType.INDIVIDUAL;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Column(name = "city", length = 255)
    private String city;

    @Column(name = "postal_code", length = 255)
    private String postalCode;

    @Column(name = "country", nullable = false, length = 255)
    private String country = "Tanzania";
}
