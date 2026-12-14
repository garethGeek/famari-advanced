package com.famari.accounting.dto.asset;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** Record one month of depreciation (PHP AccountingController@calculateDepreciation). */
@Data
public class DepreciationRequestDto {

    @NotNull
    private Long assetId;

    @NotNull
    private LocalDate depreciationDate;

    @Size(max = 2000)
    private String notes;
}
