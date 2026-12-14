package com.famari.workshop.dto.sparepart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary cards of the spare parts list (PHP workshop/parts/index), over all parts.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SparePartStatsDto {

    private long totalParts;
    private long inStock;
    private long lowStock;
    private long outOfStock;
}
