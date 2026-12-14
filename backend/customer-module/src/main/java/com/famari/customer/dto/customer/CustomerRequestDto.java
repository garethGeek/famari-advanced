package com.famari.customer.dto.customer;

import com.famari.customer.enums.customer.CustomerStatus;
import com.famari.customer.enums.customer.CustomerType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Create or update a customer (PHP CustomerController::store / ::update validation rules).
 * city, postalCode, country and status are optional extras: the columns exist in the table.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDto {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name may not be longer than 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @NotBlank(message = "Phone is required")
    @Size(max = 20, message = "Phone may not be longer than 20 characters")
    private String phone;

    @NotNull(message = "Customer type is required")
    private CustomerType type;

    @Size(max = 5000, message = "Address may not be longer than 5000 characters")
    private String address;

    @Size(max = 5000, message = "Notes may not be longer than 5000 characters")
    private String notes;

    @Size(max = 255, message = "City may not be longer than 255 characters")
    private String city;

    @Size(max = 255, message = "Postal code may not be longer than 255 characters")
    private String postalCode;

    @Size(max = 255, message = "Country may not be longer than 255 characters")
    private String country;

    /** Optional. New customers default to ACTIVE; on update a null keeps the current status. */
    private CustomerStatus status;
}
