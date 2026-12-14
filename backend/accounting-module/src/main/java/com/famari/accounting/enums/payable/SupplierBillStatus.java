package com.famari.accounting.enums.payable;

/**
 * Values of supplier_bills.status (PHP values: draft, pending, approved, paid, overdue, cancelled).
 * PARTIAL was added: PHP AccountingController@storeSupplierPayment sets 'partial' after a part payment.
 */
public enum SupplierBillStatus {
    DRAFT,
    PENDING,
    APPROVED,
    PARTIAL,
    PAID,
    OVERDUE,
    CANCELLED
}
