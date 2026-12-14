package com.famari.finance.mapper.cashreceipt;

import com.famari.finance.dto.cashreceipt.CashReceiptResponseDto;
import com.famari.finance.entity.cashreceipt.CashReceipt;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * CashReceipt entity -> DTO. Call inside a transaction (bank account is lazy).
 */
@Component
@RequiredArgsConstructor
public class CashReceiptMapper {

    private final RelatedRecordMapper related;

    public CashReceiptResponseDto toDto(CashReceipt receipt) {
        return CashReceiptResponseDto.builder()
                .id(receipt.getId())
                .receiptNumber(receipt.getReceiptNumber())
                .receiptDate(receipt.getReceiptDate())
                .receivedFrom(receipt.getReceivedFrom())
                .amount(receipt.getAmount())
                .paymentMethod(receipt.getPaymentMethod())
                .bankAccountId(receipt.getBankAccount() != null ? receipt.getBankAccount().getId() : null)
                .bankAccountName(receipt.getBankAccount() != null ? receipt.getBankAccount().getAccountName() : null)
                .bankAccount(related.toBankAccount(receipt.getBankAccount()))
                .referenceNumber(receipt.getReferenceNumber())
                .status(receipt.getStatus())
                .description(receipt.getDescription())
                .createdAt(receipt.getCreatedAt())
                .createdBy(receipt.getCreatedBy())
                .updatedAt(receipt.getUpdatedAt())
                .build();
    }
}
