package com.famari.workshop.mapper.sparepart;

import com.famari.common.dto.LookupDto;
import com.famari.workshop.dto.sparepart.SparePartResponseDto;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.sparepart.SparePartStockStatus;
import org.springframework.stereotype.Component;

/**
 * SparePart -> DTOs.
 */
@Component
public class SparePartMapper {

    public SparePartResponseDto toDto(SparePart part) {
        SparePartStockStatus stockStatus = SparePartStockStatus.of(part.getStockQuantity(), part.getMinimumStock());
        return SparePartResponseDto.builder()
                .id(part.getId())
                .partNumber(part.getPartNumber())
                .name(part.getName())
                .description(part.getDescription())
                .category(part.getCategory())
                .brand(part.getBrand())
                .modelCompatibility(part.getModelCompatibility())
                .unitCost(part.getUnitCost())
                .stockQuantity(part.getStockQuantity())
                .minimumStock(part.getMinimumStock())
                .supplier(part.getSupplier())
                .location(part.getLocation())
                .status(part.getStatus())
                .unit(part.getUnit())
                .warrantyPeriod(part.getWarrantyPeriod())
                .critical(Boolean.TRUE.equals(part.getIsCritical()))
                .stockStatus(stockStatus)
                .lowStock(stockStatus != SparePartStockStatus.IN_STOCK)
                .createdAt(part.getCreatedAt())
                .updatedAt(part.getUpdatedAt())
                .build();
    }

    /** Dropdown: name, code = part number. */
    public LookupDto toLookup(SparePart part) {
        return new LookupDto(part.getId(), part.getName(), part.getPartNumber());
    }
}
