package com.famari.inventory.serviceimpl.item;

import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.constants.InventoryConstants;
import com.famari.inventory.dto.item.InventoryItemRequestDto;
import com.famari.inventory.dto.item.InventoryItemResponseDto;
import com.famari.inventory.dto.item.InventoryStatsResponseDto;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.entity.supplier.Supplier;
import com.famari.inventory.enums.item.InventoryItemStatus;
import com.famari.inventory.enums.item.StockLevel;
import com.famari.inventory.enums.movement.StockMovementType;
import com.famari.inventory.mapper.item.InventoryItemMapper;
import com.famari.inventory.repository.item.InventoryItemRepository;
import com.famari.inventory.repository.item.InventoryItemSpecifications;
import com.famari.inventory.repository.movement.StockMovementRepository;
import com.famari.inventory.repository.supplier.SupplierRepository;
import com.famari.inventory.service.item.InventoryItemService;
import com.famari.inventory.serviceimpl.movement.StockLedger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryItemServiceImpl implements InventoryItemService {

    private static final String MODEL = "InventoryItem";

    private final InventoryItemRepository itemRepository;
    private final SupplierRepository supplierRepository;
    private final StockMovementRepository movementRepository;
    private final StockLedger stockLedger;
    private final InventoryItemMapper itemMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryItemResponseDto> search(String search, String category, InventoryItemStatus status,
                                                 StockLevel stockLevel, Long supplierId, Pageable pageable) {
        Specification<InventoryItem> spec = Specification
                .where(SpecificationUtil.<InventoryItem>search(search, "name", "sku", "category", "location"))
                .and(InventoryItemSpecifications.category(category))
                .and(InventoryItemSpecifications.status(status))
                .and(InventoryItemSpecifications.stockLevel(stockLevel))
                .and(InventoryItemSpecifications.supplierId(supplierId));
        return itemRepository.findAll(spec, pageable).map(itemMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(String search) {
        Specification<InventoryItem> spec = Specification
                .where(InventoryItemSpecifications.status(InventoryItemStatus.ACTIVE))
                .and(SpecificationUtil.search(search, "name", "sku"));
        return itemRepository.findAll(spec, Sort.by("name")).stream().map(itemMapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> categories() {
        return itemRepository.findDistinctCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryStatsResponseDto stats() {
        return InventoryStatsResponseDto.builder()
                .totalItems(itemRepository.count())
                .activeItems(itemRepository.countByStatus(InventoryItemStatus.ACTIVE.value()))
                .lowStockItems(itemRepository.countLowStock())
                .outOfStockItems(itemRepository.countOutOfStock())
                .totalStockValue(MoneyUtil.round(itemRepository.sumStockValue()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryItemResponseDto getById(Long id) {
        return itemMapper.toDto(itemRepository.findWithSupplierById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", id)));
    }

    @Override
    @Transactional
    public InventoryItemResponseDto create(InventoryItemRequestDto request) {
        String sku = request.getSku().trim();
        if (itemRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateResourceException("The item code has already been taken");
        }
        validateLevels(request);

        InventoryItem item = new InventoryItem();
        apply(item, request);
        item.setStatus((request.getStatus() != null ? request.getStatus() : InventoryItemStatus.ACTIVE).value());
        item.setQuantityInStock(0);
        itemRepository.save(item);

        int opening = request.getQuantityInStock() == null ? 0 : request.getQuantityInStock();
        if (opening > 0) {
            stockLedger.record(item, StockMovementType.IN, opening, today(),
                    InventoryConstants.OPENING_STOCK_REFERENCE, "Opening stock", item.getUnitPrice());
        }
        auditTrail.log(InventoryConstants.AUDIT_ITEM_CREATED, MODEL, item.getId(), itemMapper.snapshot(item));
        return itemMapper.toDto(item);
    }

    @Override
    @Transactional
    public InventoryItemResponseDto update(Long id, InventoryItemRequestDto request) {
        InventoryItem item = itemRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", id));
        String sku = request.getSku().trim();
        if (itemRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new DuplicateResourceException("The item code has already been taken");
        }
        validateLevels(request);

        Map<String, Object> before = itemMapper.snapshot(item);
        apply(item, request);
        if (request.getStatus() != null) {
            item.setStatus(request.getStatus().value());
        }

        int current = item.getQuantityInStock() == null ? 0 : item.getQuantityInStock();
        int target = request.getQuantityInStock() == null ? current : request.getQuantityInStock();
        if (target != current) {
            stockLedger.record(item, StockMovementType.ADJUSTMENT, target - current, today(),
                    InventoryConstants.ITEM_FORM_REFERENCE,
                    "Quantity changed in the item form from " + current + " to " + target, item.getUnitPrice());
        }
        itemRepository.save(item);
        auditTrail.logChange(InventoryConstants.AUDIT_ITEM_UPDATED, MODEL, item.getId(), before, itemMapper.snapshot(item));
        return itemMapper.toDto(item);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        InventoryItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item", id));
        Map<String, Object> details = itemMapper.snapshot(item);
        int movements = movementRepository.deleteByInventoryItemId(id);
        itemRepository.delete(item);
        // Flush now so a reference from another module (e.g. a requisition line) fails here as 409 DATA_IN_USE
        itemRepository.flush();
        details.put("movements_deleted", movements);
        auditTrail.log(InventoryConstants.AUDIT_ITEM_DELETED, MODEL, id, details);
    }

    /** Copies the form fields except quantity and status. */
    private void apply(InventoryItem item, InventoryItemRequestDto request) {
        item.setSku(request.getSku().trim());
        item.setName(request.getName().trim());
        item.setDescription(StringUtil.trimToNull(request.getDescription()));
        item.setCategory(StringUtil.trimToNull(request.getCategory()));
        item.setMinimumStockLevel(request.getMinimumStockLevel() == null ? 0 : request.getMinimumStockLevel());
        item.setMaximumStockLevel(request.getMaximumStockLevel());
        item.setUnitPrice(request.getUnitPrice() == null ? null : MoneyUtil.round(request.getUnitPrice()));
        item.setUnitOfMeasure(StringUtil.trimToNull(request.getUnitOfMeasure()));
        item.setLocation(StringUtil.trimToNull(request.getLocation()));
        item.setSupplier(resolveSupplier(request.getSupplierId()));
    }

    private Supplier resolveSupplier(Long supplierId) {
        if (supplierId == null) {
            return null;
        }
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new BadRequestException("The selected supplier does not exist"));
    }

    private static void validateLevels(InventoryItemRequestDto request) {
        Integer min = request.getMinimumStockLevel();
        Integer max = request.getMaximumStockLevel();
        if (min != null && max != null && max < min) {
            throw new BadRequestException("Maximum stock level cannot be lower than the minimum stock level");
        }
    }

    private static LocalDate today() {
        return LocalDate.now(InventoryConstants.ZONE);
    }
}
