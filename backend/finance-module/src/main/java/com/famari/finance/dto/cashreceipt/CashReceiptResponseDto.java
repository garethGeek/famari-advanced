package com.famari.finance.dto.cashreceipt;

import com.famari.finance.dto.related.BankAccountSummaryDto;
import com.famari.finance.enums.cashreceipt.CashReceiptPaymentMethod;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One cash receipt with its bank account.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashReceiptResponseDto {

    private Long id;
    private String receiptNumber;
    private LocalDate receiptDate;
    private String receivedFrom;
    private BigDecimal amount;
    private CashReceiptPaymentMethod paymentMethod;
    private Long bankAccountId;
    private String bankAccountName;
    private BankAccountSummaryDto bankAccount;
    private String referenceNumber;
    private CashReceiptStatus status;
    private String description;

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
}
