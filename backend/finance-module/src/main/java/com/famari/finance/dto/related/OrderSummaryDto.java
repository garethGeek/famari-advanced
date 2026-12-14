package com.famari.finance.dto.related;

import com.famari.customer.enums.order.CustomerOrderStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Customer order linked to an income, revenue or invoice.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSummaryDto {

    private Long id;
    private String orderNumber;
    private CustomerOrderStatus status;
    private LocalDateTime createdAt;
}
