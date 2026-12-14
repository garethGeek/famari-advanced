package com.famari.finance.dto.cashreceipt;

import com.famari.finance.enums.cashreceipt.CashReceiptPaymentMethod;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filters of the cash receipt list (PHP index: search, payment method, status, date range).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashReceiptFilterDto {

    private String search;
    private CashReceiptPaymentMethod paymentMethod;
    private CashReceiptStatus status;
    private Long bankAccountId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
}
