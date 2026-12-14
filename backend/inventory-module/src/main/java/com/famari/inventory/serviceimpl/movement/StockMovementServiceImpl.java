package com.famari.inventory.serviceimpl.movement;

import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.SpecificationUtil;
import com.famari.inventory.constants.InventoryConstants;
import com.famari.inventory.dto.movement.StockMovementRequestDto;
import com.famari.inventory.dto.movement.StockMovementResponseDto;
import com.famari.inventory.entity.item.InventoryItem;
import com.famari.inventory.entity.movement.StockMovement;
import com.famari.inventory.enums.movement.StockMovementType;
import com.famari.inventory.mapper.movement.StockMovementMapper;
import com.famari.inventory.repository.item.InventoryItemRepository;
import com.famari.inventory.repository.movement.StockMovementRepository;
import com.famari.inventory.service.movement.StockMovementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockMovementServiceImpl implements StockMovementService {

    private final StockMovementRepository movementRepository;
    private final InventoryItemRepository itemRepository;
    private final StockLedger stockLedger;
    private final StockMovementMapper movementMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<StockMovementResponseDto> search(String search, Long inventoryItemId, StockMovementType type,
                                                 LocalDate dateFrom, LocalDate dateTo, Pageable pageable) {
        Specification<StockMovement> spec = Specification
                .where(SpecificationUtil.<StockMovement>search(search, "inventoryItem.name", "inventoryItem.sku", "reference", "notes"))
                .and(itemId(inventoryItemId))
                .and(SpecificationUtil.equal("type", type))
                .and(SpecificationUtil.dateBetween("movementDate", dateFrom, dateTo));
        return movementRepository.findAll(spec, withNewestFirstTieBreaker(pageable)).map(movementMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public StockMovementResponseDto getById(Long id) {
        return movementMapper.toDto(movementRepository.findWithItemById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock movement", id)));
    }

    @Override
    @Transactional
    public StockMovementResponseDto create(StockMovementRequestDto request) {
        if (request.getMovementDate().isAfter(LocalDate.now(InventoryConstants.ZONE))) {
            throw new BadRequestException("The movement date cannot be in the future");
        }
        InventoryItem item = itemRepository.findByIdForUpdate(request.getInventoryItemId())
                .orElseThrow(() -> new BadRequestException("The selected item does not exist"));
        StockMovement movement = stockLedger.record(item, request.getType(), request.getQuantity(),
                request.getMovementDate(), request.getReference(), request.getNotes(), request.getUnitCost());
        return movementMapper.toDto(movement);
    }

    private static Specification<StockMovement> itemId(Long inventoryItemId) {
        return (root, query, cb) -> inventoryItemId == null ? null
                : cb.equal(root.get("inventoryItem").get("id"), inventoryItemId);
    }

    /** Movements on the same date keep the order they were recorded in. */
    private static Pageable withNewestFirstTieBreaker(Pageable pageable) {
        if (pageable.getSort().getOrderFor("id") != null) {
            return pageable;
        }
        Sort sort = pageable.getSort().and(Sort.by(Sort.Direction.DESC, "id"));
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
