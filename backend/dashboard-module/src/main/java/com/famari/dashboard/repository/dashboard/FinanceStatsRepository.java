package com.famari.dashboard.repository.dashboard;

import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.enums.receivable.CustomerInvoiceStatus;
import com.famari.dashboard.util.DateRange;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import com.famari.finance.enums.income.IncomePaymentStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Money aggregates for the dashboard (entities CustomerInvoice, CustomerPayment, CashReceipt, Income, Expense,
 * SupplierBill, BankAccount, BankTransaction). Amounts are summed as stored, without currency conversion (as in PHP).
 */
@Repository
public class FinanceStatsRepository extends AggregateQuerySupport {

    /** Total amount of customer invoices dated in the period, cancelled invoices excluded. */
    public BigDecimal sumInvoices(DateRange period) {
        return sum("""
                select coalesce(sum(i.totalAmount), 0) from CustomerInvoice i
                where i.invoiceDate between :periodStart and :periodEnd and i.status <> :cancelled
                """, Map.of("periodStart", period.from(), "periodEnd", period.to(), "cancelled", CustomerInvoiceStatus.CANCELLED));
    }

    /** Customer payments dated in the period. */
    public BigDecimal sumCustomerPayments(DateRange period) {
        return sum("""
                select coalesce(sum(p.amount), 0) from CustomerPayment p
                where p.paymentDate between :periodStart and :periodEnd
                """, Map.of("periodStart", period.from(), "periodEnd", period.to()));
    }

    /** Cash receipts dated in the period, cancelled receipts excluded. */
    public BigDecimal sumCashReceipts(DateRange period) {
        return sum("""
                select coalesce(sum(c.amount), 0) from CashReceipt c
                where c.receiptDate between :periodStart and :periodEnd and c.status <> :cancelled
                """, Map.of("periodStart", period.from(), "periodEnd", period.to(), "cancelled", CashReceiptStatus.CANCELLED));
    }

    /** Net amount of income records dated in the period, cancelled ones excluded. */
    public BigDecimal sumIncome(DateRange period) {
        return sum("""
                select coalesce(sum(i.netAmount), 0) from Income i
                where i.incomeDate between :periodStart and :periodEnd and i.paymentStatus <> :cancelled
                """, Map.of("periodStart", period.from(), "periodEnd", period.to(), "cancelled", IncomePaymentStatus.CANCELLED));
    }

    /** Expenses dated in the period. */
    public BigDecimal sumExpenses(DateRange period) {
        return sum("""
                select coalesce(sum(e.amount), 0) from Expense e
                where e.expenseDate between :periodStart and :periodEnd
                """, Map.of("periodStart", period.from(), "periodEnd", period.to()));
    }

    /** Total amount of supplier bills dated in the period, cancelled bills excluded. */
    public BigDecimal sumSupplierBills(DateRange period) {
        return sum("""
                select coalesce(sum(b.totalAmount), 0) from SupplierBill b
                where b.billDate between :periodStart and :periodEnd and b.status <> :cancelled
                """, Map.of("periodStart", period.from(), "periodEnd", period.to(), "cancelled", SupplierBillStatus.CANCELLED));
    }

    /** Current balance of bank accounts that are active (or have no active flag). */
    public BigDecimal sumActiveBankBalances() {
        return sum("""
                select coalesce(sum(b.currentBalance), 0) from BankAccount b
                where b.isActive = true or b.isActive is null
                """);
    }

    public long countBankTransactions(DateRange period) {
        return count("""
                select count(t) from BankTransaction t
                where t.transactionDate between :periodStart and :periodEnd
                """, Map.of("periodStart", period.from(), "periodEnd", period.to()));
    }
}
