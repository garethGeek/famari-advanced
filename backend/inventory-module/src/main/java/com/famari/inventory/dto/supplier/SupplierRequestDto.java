package com.famari.inventory.dto.supplier;

import com.famari.inventory.enums.supplier.SupplierStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Create/update a supplier (PHP inventory/suppliers/create and edit forms: Supplier Name,
 * Contact Person, Phone, Email, Address; plus the tax_number and status columns).
 */
@Getter
@Setter
@NoArgsConstructor
public class SupplierRequestDto {

    @NotBlank(message = "Supplier name is required")
    @Size(max = 255, message = "Supplier name may not be longer than 255 characters")
    private String name;

    @Size(max = 255, message = "Contact person may not be longer than 255 characters")
    private String contactPerson;

    @Size(max = 50, message = "Phone may not be longer than 50 characters")
    private String phone;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email may not be longer than 255 characters")
    private String email;

    @Size(max = 2000, message = "Address may not be longer than 2000 characters")
    private String address;

    @Size(max = 100, message = "Tax number may not be longer than 100 characters")
    private String taxNumber;

    /** Defaults to ACTIVE. */
    private SupplierStatus status;
}
