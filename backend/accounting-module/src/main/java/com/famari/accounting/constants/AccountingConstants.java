package com.famari.accounting.constants;

import com.famari.accounting.enums.journal.JournalEntryStatus;

import java.util.List;

/**
 * Accounting module constants: reference-number prefixes and journal reference types.
 */
public final class AccountingConstants {

    private AccountingConstants() {
    }

    /** Journal number "JE-2026-000001" (PHP AccountingController@storeJournalEntry). */
    public static final String JOURNAL_PREFIX = "JE-";
    /** Customer invoice number "INV-2026-000001" (PHP AccountingController@storeInvoice). */
    public static final String INVOICE_PREFIX = "INV-";
    /** Supplier bill number "BILL-2026-000001" (PHP never generated one; bill_number is NOT NULL). */
    public static final String BILL_PREFIX = "BILL-";
    /** Customer payment number "CP-2026-000001" (PHP never generated one; payment_number is NOT NULL). */
    public static final String CUSTOMER_PAYMENT_PREFIX = "CP-";
    /** Supplier payment number "SP-2026-000001". */
    public static final String SUPPLIER_PAYMENT_PREFIX = "SP-";
    public static final int NUMBER_PADDING = 6;

    /** journal_entries.reference_type values written by the system (the PHP form used manual/invoice/payment/expense/adjustment). */
    public static final String REF_MANUAL = "manual";
    public static final String REF_REVERSAL = "reversal";
    public static final String REF_DEPRECIATION = "depreciation";
    public static final String REF_BANK_TRANSACTION = "bank_transaction";

    /** Entries whose lines count in balances and reports: posted ones, and reversed ones (their reversal entry offsets them). */
    public static final List<JournalEntryStatus> LEDGER_STATUSES = List.of(JournalEntryStatus.POSTED, JournalEntryStatus.REVERSED);
}
