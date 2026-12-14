package com.famari.accounting.mapper.payable;

import com.famari.accounting.dto.payable.BillLineResponseDto;
import com.famari.accounting.dto.payable.SupplierBillResponseDto;
import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.payable.BillLineItem;
import com.famari.accounting.entity.payable.SupplierBill;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.mapper.account.ChartOfAccountMapper;
import com.famari.inventory.entity.supplier.Supplier;
import com.famari.uaa.entity.user.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

/** SupplierBill -> DTOs. Call inside a transaction. */
@Component
public class SupplierBillMapper {

    /** List row (supplier must be fetched). */
    public SupplierBillResponseDto toListDto(SupplierBill b, LocalDate today) {
        Supplier supplier = b.getSupplier();
        long days = daysOverdue(b, today);
        return SupplierBillResponseDto.builder()
                .id(b.getId())
                .billNumber(b.getBillNumber())
                .supplierInvoiceNumber(b.getSupplierInvoiceNumber())
                .supplierId(supplier == null ? null : supplier.getId())
                .supplierName(supplier == null ? null : supplier.getName())
                .supplierContactPerson(supplier == null ? null : supplier.getContactPerson())
                .billDate(b.getBillDate())
                .dueDate(b.getDueDate())
                .subtotal(b.getSubtotal())
                .taxAmount(b.getTaxAmount())
                .totalAmount(b.getTotalAmount())
                .paidAmount(b.getPaidAmount())
                .outstandingAmount(b.getOutstandingAmount())
                .status(b.getStatus())
                .description(b.getDescription())
                .purchaseOrderNumber(b.getPurchaseOrderNumber())
                .overdue(days > 0)
                .daysOverdue(days)
                .createdById(b.getCreatedByUser() == null ? null : b.getCreatedByUser().getId())
                .approvedById(b.getApprovedBy() == null ? null : b.getApprovedBy().getId())
                .approvedAt(b.getApprovedAt())
                .createdAt(b.getCreatedAt())
                .build();
    }

    /** Full bill with line items, payments and user names. */
    public SupplierBillResponseDto toDto(SupplierBill b, List<SupplierPaymentResponseDto> payments, LocalDate today) {
        SupplierBillResponseDto dto = toListDto(b, today);
        dto.setCreatedByName(name(b.getCreatedByUser()));
        dto.setApprovedByName(name(b.getApprovedBy()));
        dto.setLineItems(b.getBillLineItems().stream()
                .sorted(Comparator.comparing(BillLineItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toLineDto)
                .toList());
        dto.setPayments(payments);
        return dto;
    }

    public BillLineResponseDto toLineDto(BillLineItem l) {
        ChartOfAccount account = l.getChartOfAccount();
        return BillLineResponseDto.builder()
                .id(l.getId())
                .description(l.getDescription())
                .quantity(l.getQuantity())
                .unitPrice(l.getUnitPrice())
                .totalAmount(l.getTotalAmount())
                .chartOfAccountId(account == null ? null : account.getId())
                .chartOfAccountName(ChartOfAccountMapper.fullName(account))
                .build();
    }

    /** PHP SupplierBill::is_overdue / days_overdue: past the due date and not paid. */
    public static long daysOverdue(SupplierBill b, LocalDate today) {
        if (b.getDueDate() == null || b.getStatus() == SupplierBillStatus.PAID || b.getStatus() == SupplierBillStatus.CANCELLED) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(b.getDueDate(), today));
    }

    private static String name(User u) {
        return u == null ? null : u.getName();
    }
}
