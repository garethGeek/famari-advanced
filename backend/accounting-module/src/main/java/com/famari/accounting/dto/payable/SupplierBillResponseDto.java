package com.famari.accounting.dto.payable;

import com.famari.accounting.enums.payable.SupplierBillStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillResponseDto {

    private Long id;
    private String billNumber;
    private String supplierInvoiceNumber;
    private Long supplierId;
    private String supplierName;
    private String supplierContactPerson;
    private LocalDate billDate;
    private LocalDate dueDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal outstandingAmount;
    private SupplierBillStatus status;
    private String description;
    private String purchaseOrderNumber;
    /** PHP SupplierBill::is_overdue / days_overdue accessors. */
    private boolean overdue;
    private long daysOverdue;
    private Long createdById;
    private String createdByName;
    private Long approvedById;
    private String approvedByName;
    private LocalDateTime approvedAt;
    /** Detail endpoint only. */
    private List<BillLineResponseDto> lineItems;
    /** Detail endpoint only. */
    private List<SupplierPaymentResponseDto> payments;
    private LocalDateTime createdAt;
}
