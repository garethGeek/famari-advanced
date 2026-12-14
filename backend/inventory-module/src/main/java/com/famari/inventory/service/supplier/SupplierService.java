package com.famari.inventory.service.supplier;

import com.famari.common.dto.LookupDto;
import com.famari.inventory.dto.supplier.SupplierRequestDto;
import com.famari.inventory.dto.supplier.SupplierResponseDto;
import com.famari.inventory.enums.supplier.SupplierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Suppliers (PHP InventoryController suppliers*, Supplier model).
 */
public interface SupplierService {

    Page<SupplierResponseDto> search(String search, SupplierStatus status, Pageable pageable);

    /** Active suppliers for dropdowns, optionally filtered by name. */
    List<LookupDto> lookup(String search);

    /** Includes the number of linked inventory items. */
    SupplierResponseDto getById(Long id);

    SupplierResponseDto create(SupplierRequestDto request);

    SupplierResponseDto update(Long id, SupplierRequestDto request);

    /** Refused while inventory items are linked to the supplier. */
    void delete(Long id);
}
