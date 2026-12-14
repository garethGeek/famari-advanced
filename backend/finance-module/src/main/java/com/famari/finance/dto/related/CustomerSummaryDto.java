package com.famari.finance.dto.related;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Customer shown on income, revenue and invoice screens ("Bill To" block of the invoice print).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSummaryDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String postalCode;
    private String country;
}
