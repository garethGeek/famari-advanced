package com.famari.inventory.serviceimpl.supplier;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.constants.InventoryConstants;
import com.famari.inventory.dto.supplier.SupplierRequestDto;
import com.famari.inventory.dto.supplier.SupplierResponseDto;
import com.famari.inventory.entity.supplier.Supplier;
import com.famari.inventory.enums.supplier.SupplierStatus;
import com.famari.inventory.mapper.supplier.SupplierMapper;
import com.famari.inventory.repository.item.InventoryItemRepository;
import com.famari.inventory.repository.supplier.SupplierRepository;
import com.famari.inventory.service.supplier.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private static final String MODEL = "Supplier";

    private final SupplierRepository supplierRepository;
    private final InventoryItemRepository itemRepository;
    private final SupplierMapper supplierMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierResponseDto> search(String search, SupplierStatus status, Pageable pageable) {
        Specification<Supplier> spec = Specification
                .where(SpecificationUtil.<Supplier>search(search, "name", "contactPerson", "email", "phone", "taxNumber"))
                .and(SpecificationUtil.equal("status", status));
        return supplierRepository.findAll(spec, pageable).map(supplierMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(String search) {
        Specification<Supplier> spec = Specification
                .where(SpecificationUtil.<Supplier>equal("status", SupplierStatus.ACTIVE))
                .and(SpecificationUtil.search(search, "name"));
        return supplierRepository.findAll(spec, Sort.by("name")).stream().map(supplierMapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponseDto getById(Long id) {
        Supplier supplier = find(id);
        return supplierMapper.toDto(supplier, itemRepository.countBySupplierId(id));
    }

    @Override
    @Transactional
    public SupplierResponseDto create(SupplierRequestDto request) {
        Supplier supplier = new Supplier();
        apply(supplier, request);
        supplier.setStatus(request.getStatus() != null ? request.getStatus() : SupplierStatus.ACTIVE);
        supplierRepository.save(supplier);
        auditTrail.log(InventoryConstants.AUDIT_SUPPLIER_CREATED, MODEL, supplier.getId(), supplierMapper.snapshot(supplier));
        return supplierMapper.toDto(supplier, 0L);
    }

    @Override
    @Transactional
    public SupplierResponseDto update(Long id, SupplierRequestDto request) {
        Supplier supplier = find(id);
        Map<String, Object> before = supplierMapper.snapshot(supplier);
        apply(supplier, request);
        if (request.getStatus() != null) {
            supplier.setStatus(request.getStatus());
        }
        supplierRepository.save(supplier);
        auditTrail.logChange(InventoryConstants.AUDIT_SUPPLIER_UPDATED, MODEL, id, before, supplierMapper.snapshot(supplier));
        return supplierMapper.toDto(supplier, itemRepository.countBySupplierId(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Supplier supplier = find(id);
        long items = itemRepository.countBySupplierId(id);
        if (items > 0) {
            throw new DataInUseException("This supplier is linked to " + items + " inventory item(s). "
                    + "Remove it from those items or mark the supplier inactive instead.");
        }
        Map<String, Object> details = supplierMapper.snapshot(supplier);
        supplierRepository.delete(supplier);
        // Flush now so references from other modules (supplier bills, payments) fail here as 409 DATA_IN_USE
        supplierRepository.flush();
        auditTrail.log(InventoryConstants.AUDIT_SUPPLIER_DELETED, MODEL, id, details);
    }

    private Supplier find(Long id) {
        return supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
    }

    private static void apply(Supplier supplier, SupplierRequestDto request) {
        supplier.setName(request.getName().trim());
        supplier.setContactPerson(StringUtil.trimToNull(request.getContactPerson()));
        supplier.setPhone(StringUtil.trimToNull(request.getPhone()));
        String email = StringUtil.trimToNull(request.getEmail());
        supplier.setEmail(email == null ? null : email.toLowerCase(Locale.ROOT));
        supplier.setAddress(StringUtil.trimToNull(request.getAddress()));
        supplier.setTaxNumber(StringUtil.trimToNull(request.getTaxNumber()));
    }
}
