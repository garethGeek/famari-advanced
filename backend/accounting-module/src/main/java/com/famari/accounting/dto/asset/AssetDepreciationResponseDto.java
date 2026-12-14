package com.famari.accounting.dto.asset;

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
public class AssetDepreciationResponseDto {

    private Long id;
    private Long fixedAssetId;
    private String assetCode;
    private String assetName;
    private LocalDate depreciationDate;
    private BigDecimal depreciationAmount;
    private BigDecimal accumulatedDepreciation;
    private BigDecimal netBookValue;
    private Long journalEntryId;
    private String journalNumber;
    private String notes;
    private LocalDateTime createdAt;
}
