package com.famari.accounting.dto.tax;

import com.famari.accounting.enums.tax.TaxTransactionTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxTransactionResponseDto {

    private Long id;
    private Long taxConfigurationId;
    private String taxCode;
    private String taxName;
    private LocalDate transactionDate;
    private TaxTransactionTransactionType transactionType;
    private BigDecimal baseAmount;
    private BigDecimal taxAmount;
    private String referenceNumber;
    private String description;
    private String sourceDocumentType;
    private Long sourceDocumentId;
    private Long journalEntryId;
    private String journalNumber;
    private LocalDateTime createdAt;
}
