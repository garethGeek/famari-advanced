package com.famari.inventory.mapper.supplier;

import com.famari.common.dto.LookupDto;
import com.famari.inventory.dto.supplier.SupplierResponseDto;
import com.famari.inventory.entity.supplier.Supplier;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Supplier entity -> DTOs.
 */
@Component
public class SupplierMapper {

    public SupplierResponseDto toDto(Supplier supplier) {
        return toDto(supplier, null);
    }

    public SupplierResponseDto toDto(Supplier supplier, Long itemCount) {
        return SupplierResponseDto.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactPerson(supplier.getContactPerson())
                .phone(supplier.getPhone())
                .email(supplier.getEmail())
                .address(supplier.getAddress())
                .taxNumber(supplier.getTaxNumber())
                .status(supplier.getStatus())
                .itemCount(itemCount)
                .createdAt(supplier.getCreatedAt())
                .createdBy(supplier.getCreatedBy())
                .updatedAt(supplier.getUpdatedAt())
                .updatedBy(supplier.getUpdatedBy())
                .build();
    }

    /** {id, name, code = tax number} for dropdowns. */
    public LookupDto toLookup(Supplier supplier) {
        return new LookupDto(supplier.getId(), supplier.getName(), supplier.getTaxNumber());
    }

    /** Values written to the audit log. */
    public Map<String, Object> snapshot(Supplier supplier) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", supplier.getName());
        m.put("contact_person", supplier.getContactPerson());
        m.put("phone", supplier.getPhone());
        m.put("email", supplier.getEmail());
        m.put("address", supplier.getAddress());
        m.put("tax_number", supplier.getTaxNumber());
        m.put("status", supplier.getStatus());
        return m;
    }
}
