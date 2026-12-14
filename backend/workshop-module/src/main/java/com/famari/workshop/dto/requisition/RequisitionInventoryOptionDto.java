package com.famari.workshop.dto.requisition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Active inventory item offered on the requisition form (PHP create/edit: InventoryItem where
 * status = active, with name, category, unit price and unit of measure).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionInventoryOptionDto {

    private Long id;
    private String name;
    private String sku;
    private String category;
    private BigDecimal unitPrice;
    private String unitOfMeasure;
    private Integer quantityInStock;
}
