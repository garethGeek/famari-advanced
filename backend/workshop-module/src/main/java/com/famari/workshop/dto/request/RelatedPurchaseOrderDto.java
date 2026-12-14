package com.famari.workshop.dto.request;

import com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Purchase order raised for a maintenance request (parts shortage).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelatedPurchaseOrderDto {

    private Long id;
    private String poNumber;
    private PurchaseOrderStatus status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
