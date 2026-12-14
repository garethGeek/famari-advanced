package com.famari.workshop.service.sparepart;

import com.famari.common.dto.LookupDto;
import com.famari.workshop.dto.sparepart.SparePartRequestDto;
import com.famari.workshop.dto.sparepart.SparePartResponseDto;
import com.famari.workshop.dto.sparepart.SparePartStatsDto;
import com.famari.workshop.dto.sparepart.StockAdjustmentRequestDto;
import com.famari.workshop.enums.sparepart.SparePartStatus;
import com.famari.workshop.enums.sparepart.SparePartStockStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Spare parts inventory (PHP MaintenanceWorkflowController: partsIndex, storePart).
 */
public interface SparePartService {

    /** inStock=true keeps parts with stock above zero (the parts request dropdown of PHP). */
    Page<SparePartResponseDto> search(String search, String category, SparePartStockStatus stockStatus,
                                      SparePartStatus status, Boolean inStock, Pageable pageable);

    SparePartStatsDto stats();

    /** Active parts by name; inStock=true keeps parts with stock above zero. */
    List<LookupDto> lookup(Boolean inStock);

    SparePartResponseDto getById(Long id);

    SparePartResponseDto create(SparePartRequestDto request);

    SparePartResponseDto update(Long id, SparePartRequestDto request);

    SparePartResponseDto adjustStock(Long id, StockAdjustmentRequestDto request);
}
