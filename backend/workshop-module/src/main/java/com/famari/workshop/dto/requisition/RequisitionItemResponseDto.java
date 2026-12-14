package com.famari.workshop.dto.requisition;

import com.famari.workshop.enums.requisition.RequisitionListItemStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionItemResponseDto {

    private Long id;
    private String itemName;
    private String description;
    /** spare_part, material, supply, other. */
    private String itemType;
    private Long inventoryItemId;
    private Integer quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String remarks;
    private RequisitionListItemStatus status;
}
