package com.famari.accounting.entity.receivable;

import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "invoice_line_items" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "invoice_line_items",
    indexes = {
        @Index(name = "invoice_line_items_customer_invoice_id_foreign", columnList = "customer_invoice_id"),
        @Index(name = "invoice_line_items_chart_of_account_id_foreign", columnList = "chart_of_account_id")
    })
public class InvoiceLineItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_invoice_id", nullable = false)
    private CustomerInvoice customerInvoice;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "quantity", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity = new BigDecimal("1.00");

    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice = new BigDecimal("0.00");

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = new BigDecimal("0.00");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_account_id")
    private ChartOfAccount chartOfAccount;
}
