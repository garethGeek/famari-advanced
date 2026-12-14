package com.famari.customer.mapper.customer;

import com.famari.common.dto.LookupDto;
import com.famari.common.util.StringUtil;
import com.famari.customer.dto.customer.CustomerResponseDto;
import com.famari.customer.entity.customer.Customer;
import org.springframework.stereotype.Component;

/**
 * Customer entity -> DTOs.
 */
@Component
public class CustomerMapper {

    public CustomerResponseDto toDto(Customer customer) {
        return CustomerResponseDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .type(customer.getType())
                .status(customer.getStatus())
                .address(customer.getAddress())
                .city(customer.getCity())
                .postalCode(customer.getPostalCode())
                .country(customer.getCountry())
                .fullAddress(fullAddress(customer))
                .notes(customer.getNotes())
                .createdAt(customer.getCreatedAt())
                .createdBy(customer.getCreatedBy())
                .updatedAt(customer.getUpdatedAt())
                .updatedBy(customer.getUpdatedBy())
                .build();
    }

    public CustomerResponseDto toDetailDto(Customer customer, long ordersCount) {
        CustomerResponseDto dto = toDto(customer);
        dto.setOrdersCount(ordersCount);
        return dto;
    }

    /** id, name and the customer type as code (the PHP trip form showed "Name (Type)"). */
    public LookupDto toLookup(Customer customer) {
        return new LookupDto(customer.getId(), customer.getName(),
                customer.getType() == null ? null : StringUtil.humanize(customer.getType().name()));
    }

    /** PHP Customer::getFullAddressAttribute: "address, city, country postal_code" (state does not exist). */
    private String fullAddress(Customer customer) {
        StringBuilder sb = new StringBuilder();
        append(sb, customer.getAddress(), "");
        append(sb, customer.getCity(), ", ");
        append(sb, customer.getCountry(), ", ");
        append(sb, customer.getPostalCode(), " ");
        return sb.isEmpty() ? null : sb.toString();
    }

    private void append(StringBuilder sb, String part, String separator) {
        if (StringUtil.hasText(part)) {
            sb.append(sb.isEmpty() ? "" : separator).append(part.trim());
        }
    }
}
