package com.famari.workshop.serviceimpl.sparepart;

import com.famari.common.audit.AuditTrail;
import com.famari.common.constants.ResponseCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.workshop.dto.sparepart.SparePartRequestDto;
import com.famari.workshop.dto.sparepart.SparePartResponseDto;
import com.famari.workshop.dto.sparepart.SparePartStatsDto;
import com.famari.workshop.dto.sparepart.StockAdjustmentRequestDto;
import com.famari.workshop.entity.sparepart.SparePart;
import com.famari.workshop.enums.sparepart.SparePartStatus;
import com.famari.workshop.enums.sparepart.SparePartStockStatus;
import com.famari.workshop.mapper.sparepart.SparePartMapper;
import com.famari.workshop.repository.sparepart.SparePartRepository;
import com.famari.workshop.service.sparepart.SparePartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SparePartServiceImpl implements SparePartService {

    private final SparePartRepository sparePartRepository;
    private final SparePartMapper sparePartMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<SparePartResponseDto> search(String search, String category, SparePartStockStatus stockStatus,
                                             SparePartStatus status, Boolean inStock, Pageable pageable) {
        Specification<SparePart> spec = Specification
                .where(SpecificationUtil.<SparePart>search(search, "name", "partNumber", "description", "category",
                        "supplier", "brand", "location"))
                .and(SpecificationUtil.equal("category", StringUtil.trimToNull(category)))
                .and(SpecificationUtil.equal("status", status))
                .and(stockStatus(stockStatus));
        if (Boolean.TRUE.equals(inStock)) {
            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0));
        }
        return sparePartRepository.findAll(spec, pageable).map(sparePartMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public SparePartStatsDto stats() {
        return SparePartStatsDto.builder()
                .totalParts(sparePartRepository.count())
                .inStock(sparePartRepository.countInStock())
                .lowStock(sparePartRepository.countLowStock())
                .outOfStock(sparePartRepository.countByStockQuantityLessThanEqual(0))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(Boolean inStock) {
        Specification<SparePart> spec = Specification.where(SpecificationUtil.equal("status", SparePartStatus.ACTIVE));
        if (Boolean.TRUE.equals(inStock)) {
            spec = spec.and((root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0));
        }
        return sparePartRepository.findAll(spec, Sort.by("name")).stream()
                .map(sparePartMapper::toLookup)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SparePartResponseDto getById(Long id) {
        return sparePartMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public SparePartResponseDto create(SparePartRequestDto request) {
        String partNumber = request.getPartNumber().trim();
        if (sparePartRepository.existsByPartNumberIgnoreCase(partNumber)) {
            throw new DuplicateResourceException("The part number has already been taken.");
        }
        if (request.getStockQuantity() == null) {
            throw new BadRequestException("The stock quantity is required.");
        }
        SparePart part = new SparePart();
        part.setPartNumber(partNumber);
        part.setStockQuantity(request.getStockQuantity());
        apply(part, request);
        sparePartRepository.save(part);
        auditTrail.log("spare_part.created", "SparePart", part.getId(), summary(part));
        return sparePartMapper.toDto(part);
    }

    @Override
    @Transactional
    public SparePartResponseDto update(Long id, SparePartRequestDto request) {
        SparePart part = find(id);
        String partNumber = request.getPartNumber().trim();
        if (!partNumber.equalsIgnoreCase(part.getPartNumber())
                && sparePartRepository.existsByPartNumberIgnoreCaseAndIdNot(partNumber, id)) {
            throw new DuplicateResourceException("The part number has already been taken.");
        }
        Map<String, Object> before = summary(part);
        part.setPartNumber(partNumber);
        apply(part, request);
        sparePartRepository.save(part);
        auditTrail.logChange("spare_part.updated", "SparePart", part.getId(), before, summary(part));
        return sparePartMapper.toDto(part);
    }

    @Override
    @Transactional
    public SparePartResponseDto adjustStock(Long id, StockAdjustmentRequestDto request) {
        int change = request.getStockChange();
        if (change == 0) {
            throw new BadRequestException("The stock change may not be zero.");
        }
        SparePart part = sparePartRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part", id));
        int before = part.getStockQuantity();
        int after = before + change;
        if (after < 0) {
            throw new InvalidStateException("Cannot remove " + (-change) + " units: only " + before + " in stock.",
                    ResponseCode.INSUFFICIENT_STOCK);
        }
        part.setStockQuantity(after);
        sparePartRepository.save(part);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("part_number", part.getPartNumber());
        details.put("stock_before", before);
        details.put("stock_change", change);
        details.put("stock_after", after);
        details.put("reason", request.getReason().toLowerCase(Locale.ROOT));
        details.put("notes", StringUtil.trimToNull(request.getNotes()));
        auditTrail.log("spare_part.stock_adjusted", "SparePart", part.getId(), details);
        return sparePartMapper.toDto(part);
    }

    private SparePart find(Long id) {
        return sparePartRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Spare part", id));
    }

    private void apply(SparePart part, SparePartRequestDto request) {
        part.setName(request.getName().trim());
        part.setDescription(StringUtil.trimToNull(request.getDescription()));
        part.setCategory(request.getCategory().trim());
        part.setSupplier(StringUtil.trimToNull(request.getSupplier()));
        part.setBrand(StringUtil.trimToNull(request.getBrand()));
        part.setModelCompatibility(StringUtil.trimToNull(request.getModelCompatibility()));
        part.setUnitCost(MoneyUtil.round(request.getUnitCost()));
        part.setMinimumStock(request.getMinimumStock());
        part.setLocation(StringUtil.trimToNull(request.getLocation()));
        part.setUnit(StringUtil.trimToNull(request.getUnit()));
        part.setWarrantyPeriod(request.getWarrantyPeriod());
        part.setIsCritical(Boolean.TRUE.equals(request.getIsCritical()));
        part.setStatus(request.getStatus() == null ? SparePartStatus.ACTIVE : request.getStatus());
    }

    /** Stock level filter, same thresholds as PHP SparePart::stock_status. */
    private static Specification<SparePart> stockStatus(SparePartStockStatus stockStatus) {
        return (root, query, cb) -> {
            if (stockStatus == null) {
                return null;
            }
            return switch (stockStatus) {
                case OUT_OF_STOCK -> cb.lessThanOrEqualTo(root.get("stockQuantity"), 0);
                case LOW_STOCK -> cb.and(cb.greaterThan(root.get("stockQuantity"), 0),
                        cb.lessThanOrEqualTo(root.get("stockQuantity"), root.get("minimumStock")));
                case IN_STOCK -> cb.and(cb.greaterThan(root.get("stockQuantity"), 0),
                        cb.greaterThan(root.get("stockQuantity"), root.get("minimumStock")));
            };
        };
    }

    private static Map<String, Object> summary(SparePart part) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("part_number", part.getPartNumber());
        map.put("name", part.getName());
        map.put("category", part.getCategory());
        map.put("unit_cost", part.getUnitCost());
        map.put("stock_quantity", part.getStockQuantity());
        map.put("minimum_stock", part.getMinimumStock());
        map.put("status", part.getStatus());
        return map;
    }
}
