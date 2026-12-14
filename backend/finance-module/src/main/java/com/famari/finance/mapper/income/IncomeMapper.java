package com.famari.finance.mapper.income;

import com.famari.finance.dto.income.IncomeResponseDto;
import com.famari.finance.entity.income.Income;
import com.famari.finance.enums.income.IncomePaymentStatus;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Income entity -> DTO. Call inside a transaction (customer, trip and order are lazy).
 */
@Component
@RequiredArgsConstructor
public class IncomeMapper {

    private final RelatedRecordMapper related;

    public IncomeResponseDto toDto(Income income) {
        return IncomeResponseDto.builder()
                .id(income.getId())
                .incomeNumber(income.getIncomeNumber())
                .title(income.getTitle())
                .description(income.getDescription())
                .customerId(income.getCustomer() != null ? income.getCustomer().getId() : null)
                .customerName(income.getCustomer() != null ? income.getCustomer().getName() : null)
                .customer(related.toCustomer(income.getCustomer()))
                .tripId(income.getTrip() != null ? income.getTrip().getId() : null)
                .trip(related.toTrip(income.getTrip()))
                .orderId(income.getOrder() != null ? income.getOrder().getId() : null)
                .order(related.toOrder(income.getOrder()))
                .category(income.getCategory())
                .incomeType(income.getIncomeType())
                .grossAmount(income.getGrossAmount())
                .taxAmount(income.getTaxAmount())
                .discountAmount(income.getDiscountAmount())
                .netAmount(income.getNetAmount())
                .amountReceived(income.getAmountReceived())
                .amountDue(income.getAmountDue())
                .incomeDate(income.getIncomeDate())
                .dueDate(income.getDueDate())
                .paymentStatus(income.getPaymentStatus())
                .overdue(isOverdue(income))
                .paymentMethod(income.getPaymentMethod())
                .referenceNumber(income.getReferenceNumber())
                .invoiceNumber(income.getInvoiceNumber())
                .currency(income.getCurrency())
                .exchangeRate(income.getExchangeRate())
                .frequency(income.getFrequency())
                .nextOccurrence(income.getNextOccurrence())
                .isRecurring(income.getIsRecurring())
                .isActive(income.getIsActive())
                .notes(income.getNotes())
                .createdAt(income.getCreatedAt())
                .createdBy(income.getCreatedBy())
                .updatedAt(income.getUpdatedAt())
                .build();
    }

    /** Income::getIsOverdueAttribute: a due date in the past and not fully received (or cancelled). */
    public static boolean isOverdue(Income income) {
        IncomePaymentStatus status = income.getPaymentStatus();
        if (status == IncomePaymentStatus.RECEIVED || status == IncomePaymentStatus.CANCELLED) {
            return false;
        }
        if (status == IncomePaymentStatus.OVERDUE) {
            return true;
        }
        return income.getDueDate() != null && income.getDueDate().isBefore(LocalDate.now());
    }
}
