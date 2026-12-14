package com.famari.accounting.mapper.receivable;

import com.famari.accounting.dto.receivable.CustomerInvoiceResponseDto;
import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.dto.receivable.InvoiceLineResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.InvoiceLineItem;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.accounting.mapper.account.ChartOfAccountMapper;
import com.famari.customer.entity.customer.Customer;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/** CustomerInvoice -> DTOs. Call inside a transaction. */
@Component
public class CustomerInvoiceMapper {

    /** List row (customer must be fetched; no lines/payments). */
    public CustomerInvoiceResponseDto toListDto(CustomerInvoice i, LocalDate today) {
        Customer customer = i.getCustomer();
        long days = daysOverdue(i, today);
        return CustomerInvoiceResponseDto.builder()
                .id(i.getId())
                .invoiceNumber(i.getInvoiceNumber())
                .customerId(customer == null ? null : customer.getId())
                .customerName(customer == null ? null : customer.getName())
                .tripId(i.getTrip() == null ? null : i.getTrip().getId())
                .orderId(i.getOrder() == null ? null : i.getOrder().getId())
                .invoiceDate(i.getInvoiceDate())
                .dueDate(i.getDueDate())
                .subtotal(i.getSubtotal())
                .taxAmount(i.getTaxAmount())
                .discountAmount(i.getDiscountAmount())
                .totalAmount(i.getTotalAmount())
                .amountPaid(i.getAmountPaid())
                .amountDue(i.getAmountDue())
                .status(i.getStatus())
                .paidDate(i.getPaidDate())
                .paymentTerms(i.getPaymentTerms())
                .notes(i.getNotes())
                .currency(i.getCurrency())
                .exchangeRate(i.getExchangeRate())
                .chartOfAccountId(i.getChartOfAccount() == null ? null : i.getChartOfAccount().getId())
                .daysOverdue(days)
                .overdue(days > 0)
                .agingCategory(agingCategory(days))
                .createdAt(i.getCreatedAt())
                .build();
    }

    /** Full invoice with line items and payments. */
    public CustomerInvoiceResponseDto toDto(CustomerInvoice i, List<CustomerPaymentResponseDto> payments, LocalDate today) {
        CustomerInvoiceResponseDto dto = toListDto(i, today);
        dto.setChartOfAccountName(ChartOfAccountMapper.fullName(i.getChartOfAccount()));
        dto.setLineItems(i.getLineItems().stream()
                .sorted(Comparator.comparing(InvoiceLineItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toLineDto)
                .toList());
        dto.setPayments(payments);
        return dto;
    }

    public InvoiceLineResponseDto toLineDto(InvoiceLineItem l) {
        ChartOfAccount account = l.getChartOfAccount();
        return InvoiceLineResponseDto.builder()
                .id(l.getId())
                .description(l.getDescription())
                .quantity(l.getQuantity())
                .unitPrice(l.getUnitPrice())
                .totalAmount(l.getTotalAmount())
                .chartOfAccountId(account == null ? null : account.getId())
                .chartOfAccountName(ChartOfAccountMapper.fullName(account))
                .build();
    }

    /** Days past the due date for an unsettled invoice (PHP days_overdue accessor), otherwise 0. */
    public static long daysOverdue(CustomerInvoice i, LocalDate today) {
        if (i.getDueDate() == null || i.getStatus() == CustomerInvoiceStatus.PAID || i.getStatus() == CustomerInvoiceStatus.CANCELLED) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(i.getDueDate(), today));
    }

    /** PHP CustomerInvoice::getAgingCategoryAttribute. */
    public static String agingCategory(long daysOverdue) {
        if (daysOverdue <= 0) {
            return "current";
        }
        if (daysOverdue <= 30) {
            return "1-30";
        }
        if (daysOverdue <= 60) {
            return "31-60";
        }
        if (daysOverdue <= 90) {
            return "61-90";
        }
        return "90+";
    }
}
