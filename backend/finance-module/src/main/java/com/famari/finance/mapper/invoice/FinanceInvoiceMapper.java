package com.famari.finance.mapper.invoice;

import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.accounting.entity.receivable.InvoiceLineItem;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.common.util.DateUtil;
import com.famari.finance.dto.invoice.InvoiceLineItemResponseDto;
import com.famari.finance.dto.invoice.InvoicePaymentResponseDto;
import com.famari.finance.dto.invoice.InvoiceResponseDto;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * CustomerInvoice (accounting entity) -> finance invoice DTOs. Call inside a transaction.
 */
@Component
@RequiredArgsConstructor
public class FinanceInvoiceMapper {

    private final RelatedRecordMapper related;

    /** List row: header only. */
    public InvoiceResponseDto toDto(CustomerInvoice invoice) {
        LocalDate today = LocalDate.now();
        boolean overdue = isOverdue(invoice, today);
        long daysOverdue = overdue ? Math.max(0, DateUtil.daysBetween(invoice.getDueDate(), today)) : 0;
        return InvoiceResponseDto.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .customerId(invoice.getCustomer() != null ? invoice.getCustomer().getId() : null)
                .customerName(invoice.getCustomer() != null ? invoice.getCustomer().getName() : null)
                .customer(related.toCustomer(invoice.getCustomer()))
                .tripId(invoice.getTrip() != null ? invoice.getTrip().getId() : null)
                .trip(related.toTrip(invoice.getTrip()))
                .orderId(invoice.getOrder() != null ? invoice.getOrder().getId() : null)
                .order(related.toOrder(invoice.getOrder()))
                .invoiceDate(invoice.getInvoiceDate())
                .dueDate(invoice.getDueDate())
                .subtotal(invoice.getSubtotal())
                .taxAmount(invoice.getTaxAmount())
                .discountAmount(invoice.getDiscountAmount())
                .totalAmount(invoice.getTotalAmount())
                .amountPaid(invoice.getAmountPaid())
                .amountDue(invoice.getAmountDue())
                .status(invoice.getStatus())
                .paidDate(invoice.getPaidDate())
                .paymentTerms(invoice.getPaymentTerms())
                .notes(invoice.getNotes())
                .currency(invoice.getCurrency())
                .exchangeRate(invoice.getExchangeRate())
                .overdue(overdue)
                .daysOverdue(daysOverdue)
                .agingCategory(agingCategory(overdue, daysOverdue))
                .createdAt(invoice.getCreatedAt())
                .createdBy(invoice.getCreatedBy())
                .updatedAt(invoice.getUpdatedAt())
                .build();
    }

    /** Detail: header, lines (in entry order) and payments. */
    public InvoiceResponseDto toDetailDto(CustomerInvoice invoice, List<CustomerPayment> payments) {
        InvoiceResponseDto dto = toDto(invoice);
        dto.setLineItems(invoice.getLineItems().stream()
                .sorted(Comparator.comparing(InvoiceLineItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toLineDto)
                .toList());
        dto.setPayments(payments.stream().map(this::toPaymentDto).toList());
        return dto;
    }

    public InvoiceLineItemResponseDto toLineDto(InvoiceLineItem item) {
        return InvoiceLineItemResponseDto.builder()
                .id(item.getId())
                .description(item.getDescription())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalAmount(item.getTotalAmount())
                .build();
    }

    public InvoicePaymentResponseDto toPaymentDto(CustomerPayment payment) {
        return InvoicePaymentResponseDto.builder()
                .id(payment.getId())
                .paymentNumber(payment.getPaymentNumber())
                .paymentDate(payment.getPaymentDate())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .referenceNumber(payment.getReferenceNumber())
                .notes(payment.getNotes())
                .currency(payment.getCurrency())
                .createdBy(payment.getCreatedBy())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    /** CustomerInvoice::getIsOverdueAttribute (cancelled and draft invoices are never overdue). */
    public static boolean isOverdue(CustomerInvoice invoice, LocalDate today) {
        CustomerInvoiceStatus status = invoice.getStatus();
        if (status == CustomerInvoiceStatus.PAID || status == CustomerInvoiceStatus.CANCELLED
                || status == CustomerInvoiceStatus.DRAFT) {
            return false;
        }
        return status == CustomerInvoiceStatus.OVERDUE
                || (invoice.getDueDate() != null && invoice.getDueDate().isBefore(today));
    }

    /** CustomerInvoice::getAgingCategoryAttribute. */
    private static String agingCategory(boolean overdue, long days) {
        if (!overdue) {
            return "current";
        }
        if (days <= 30) {
            return "1-30";
        }
        if (days <= 60) {
            return "31-60";
        }
        if (days <= 90) {
            return "61-90";
        }
        return "90+";
    }
}
