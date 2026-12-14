package com.famari.customer.dto.customer;

import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponseDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private CustomerType type;
    private CustomerStatus status;
    private String address;
    private String city;
    private String postalCode;
    private String country;
    /** address, city, country and postal code joined (PHP Customer::full_address accessor). */
    private String fullAddress;
    private String notes;
    /** Number of orders; filled on the detail endpoint only. */
    private Long ordersCount;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}
