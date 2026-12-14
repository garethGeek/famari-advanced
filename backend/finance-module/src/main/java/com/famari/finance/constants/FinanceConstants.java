package com.famari.finance.constants;

/**
 * Reference-number prefixes and fixed values of the finance module (formats copied from the PHP models).
 */
public final class FinanceConstants {

    private FinanceConstants() {
    }

    /** Income::generateIncomeNumber -> INC-2026-00001 (sequence per year). */
    public static final String INCOME_PREFIX = "INC-";
    public static final int INCOME_PADDING = 5;

    /** Revenue::generateRevenueNumber -> REV-2026120001 (sequence per month). */
    public static final String REVENUE_PREFIX = "REV-";
    public static final int REVENUE_PADDING = 4;

    /** CustomerInvoice::generateInvoiceNumber -> INV-2026120001 (sequence per month). */
    public static final String INVOICE_PREFIX = "INV-";
    public static final int INVOICE_PADDING = 4;

    /** customer_payments.payment_number for payments recorded on a finance invoice -> PAY-202612-0001. */
    public static final String PAYMENT_PREFIX = "PAY-";
    public static final int PAYMENT_PADDING = 4;

    /** Cash receipt number (PHP create form) -> RCP-20261208-001 (sequence per day). */
    public static final String RECEIPT_PREFIX = "RCP-";
    public static final int RECEIPT_PADDING = 3;

    /** Revenue::scopeOverdue: a pending revenue older than this many days is overdue. */
    public static final int REVENUE_OVERDUE_DAYS = 30;
}
