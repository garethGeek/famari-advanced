package com.famari.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Small id/label pair for dropdowns (e.g. GET /api/v1/fleet/vehicles/lookup).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class LookupDto {

    private Long id;
    private String name;
    /** Optional short code / number (registration number, employee number, SKU ...). */
    private String code;

    public LookupDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }
}
