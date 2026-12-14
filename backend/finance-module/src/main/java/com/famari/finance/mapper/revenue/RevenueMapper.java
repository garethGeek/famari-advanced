package com.famari.finance.mapper.revenue;

import com.famari.common.util.DateUtil;
import com.famari.finance.constants.FinanceConstants;
import com.famari.finance.dto.revenue.RevenueResponseDto;
import com.famari.finance.entity.revenue.Revenue;
import com.famari.finance.enums.revenue.RevenuePaymentStatus;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Revenue entity -> DTO. Call inside a transaction (customer, trip and order are lazy).
 */
@Component
@RequiredArgsConstructor
public class RevenueMapper {

    private final RelatedRecordMapper related;

    public RevenueResponseDto toDto(Revenue revenue) {
        boolean overdue = isOverdue(revenue);
        return RevenueResponseDto.builder()
                .id(revenue.getId())
                .revenueNumber(revenue.getRevenueNumber())
                .customerId(revenue.getCustomer() != null ? revenue.getCustomer().getId() : null)
                .customerName(revenue.getCustomer() != null ? revenue.getCustomer().getName() : null)
                .customer(related.toCustomer(revenue.getCustomer()))
                .tripId(revenue.getTrip() != null ? revenue.getTrip().getId() : null)
                .trip(related.toTrip(revenue.getTrip()))
                .orderId(revenue.getOrder() != null ? revenue.getOrder().getId() : null)
                .order(related.toOrder(revenue.getOrder()))
                .description(revenue.getDescription())
                .category(revenue.getCategory())
                .amount(revenue.getAmount())
                .taxAmount(revenue.getTaxAmount())
                .totalAmount(revenue.getTotalAmount())
                .revenueDate(revenue.getRevenueDate())
                .paymentStatus(revenue.getPaymentStatus())
                .amountReceived(revenue.getAmountReceived())
                .amountDue(revenue.getAmountDue())
                .overdue(overdue)
                .daysOverdue(overdue && revenue.getRevenueDate() != null
                        ? Math.max(0, DateUtil.daysBetween(revenue.getRevenueDate(), LocalDate.now())) : 0)
                .paymentMethod(revenue.getPaymentMethod())
                .referenceNumber(revenue.getReferenceNumber())
                .currency(revenue.getCurrency())
                .exchangeRate(revenue.getExchangeRate())
                .notes(revenue.getNotes())
                .createdAt(revenue.getCreatedAt())
                .createdBy(revenue.getCreatedBy())
                .updatedAt(revenue.getUpdatedAt())
                .build();
    }

    /** Revenue::getIsOverdueAttribute: status overdue, or pending with a revenue date more than 30 days ago. */
    public static boolean isOverdue(Revenue revenue) {
        if (revenue.getPaymentStatus() == RevenuePaymentStatus.OVERDUE) {
            return true;
        }
        return revenue.getPaymentStatus() == RevenuePaymentStatus.PENDING
                && revenue.getRevenueDate() != null
                && revenue.getRevenueDate().isBefore(LocalDate.now().minusDays(FinanceConstants.REVENUE_OVERDUE_DAYS));
    }
}
