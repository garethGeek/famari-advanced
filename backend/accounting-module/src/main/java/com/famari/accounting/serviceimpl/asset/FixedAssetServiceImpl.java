package com.famari.accounting.serviceimpl.asset;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.asset.AssetDepreciationResponseDto;
import com.famari.accounting.dto.asset.DepreciationRequestDto;
import com.famari.accounting.dto.asset.FixedAssetRequestDto;
import com.famari.accounting.dto.asset.FixedAssetResponseDto;
import com.famari.accounting.dto.asset.FixedAssetSummaryDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.asset.AssetDepreciation;
import com.famari.accounting.entity.asset.FixedAsset;
import com.famari.accounting.entity.journal.JournalEntry;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.enums.asset.FixedAssetCondition;
import com.famari.accounting.mapper.asset.FixedAssetMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.asset.AssetDepreciationRepository;
import com.famari.accounting.repository.asset.FixedAssetRepository;
import com.famari.accounting.repository.asset.FixedAssetTotalsView;
import com.famari.accounting.service.asset.FixedAssetService;
import com.famari.accounting.service.journal.JournalPostingService;
import com.famari.accounting.service.journal.PostingLine;
import com.famari.accounting.util.DepreciationCalculator;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.repository.supplier.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FixedAssetServiceImpl implements FixedAssetService {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM yyyy");

    private final FixedAssetRepository assetRepository;
    private final AssetDepreciationRepository depreciationRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final SupplierRepository supplierRepository;
    private final JournalPostingService postingService;
    private final FixedAssetMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<FixedAssetResponseDto> search(String search, String category, Boolean isActive, FixedAssetCondition condition,
                                              Pageable pageable) {
        Specification<FixedAsset> spec = Specification
                .where(SpecificationUtil.<FixedAsset>search(search, "assetCode", "assetName", "serialNumber", "location"))
                .and(SpecificationUtil.equal("category", StringUtil.trimToNull(category)))
                .and(SpecificationUtil.equal("isActive", isActive))
                .and(SpecificationUtil.equal("condition", condition));
        return assetRepository.findAll(spec, pageable).map(mapper::toListDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FixedAssetSummaryDto summary() {
        FixedAssetTotalsView t = assetRepository.totals();
        BigDecimal cost = MoneyUtil.round(t.getTotalCost());
        BigDecimal depreciation = MoneyUtil.round(t.getTotalDepreciation());
        return FixedAssetSummaryDto.builder()
                .totalCost(cost)
                .totalDepreciation(depreciation)
                .netBookValue(MoneyUtil.subtract(cost, depreciation))
                .totalCurrentValue(MoneyUtil.round(t.getTotalCurrentValue()))
                .totalAssets(t.getTotalAssets() == null ? 0 : t.getTotalAssets())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> categories() {
        return assetRepository.findCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public FixedAssetResponseDto getById(Long id) {
        FixedAsset asset = find(id);
        return mapper.toDto(asset, depreciationRepository.findByFixedAssetIdOrderByDepreciationDateDesc(id));
    }

    @Override
    @Transactional
    public FixedAssetResponseDto create(FixedAssetRequestDto request) {
        String code = request.getAssetCode().trim();
        if (assetRepository.existsByAssetCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Asset code " + code + " is already used.");
        }
        FixedAsset asset = new FixedAsset();
        asset.setAccumulatedDepreciation(MoneyUtil.round(BigDecimal.ZERO));
        apply(asset, request);
        asset.setCurrentValue(asset.getPurchaseCost());
        assetRepository.save(asset);
        auditTrail.log("fixed_asset.created", "FixedAsset", asset.getId(),
                Map.of("asset_code", asset.getAssetCode(), "purchase_cost", asset.getPurchaseCost()));
        return mapper.toDto(asset, List.of());
    }

    @Override
    @Transactional
    public FixedAssetResponseDto update(Long id, FixedAssetRequestDto request) {
        FixedAsset asset = assetRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fixed asset", id));
        String code = request.getAssetCode().trim();
        if (assetRepository.existsByAssetCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("Asset code " + code + " is already used.");
        }
        apply(asset, request);
        if (asset.getAccumulatedDepreciation().compareTo(MoneyUtil.subtract(asset.getPurchaseCost(), asset.getSalvageValue())) > 0) {
            throw new BadRequestException("Cost minus salvage value cannot be less than the depreciation already recorded ("
                    + asset.getAccumulatedDepreciation() + ").");
        }
        asset.setCurrentValue(DepreciationCalculator.netBookValue(asset));
        assetRepository.save(asset);
        auditTrail.log("fixed_asset.updated", "FixedAsset", id, Map.of("asset_code", asset.getAssetCode()));
        return mapper.toDto(find(id), depreciationRepository.findByFixedAssetIdOrderByDepreciationDateDesc(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        FixedAsset asset = assetRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fixed asset", id));
        int removed = depreciationRepository.deleteByFixedAssetId(id);
        assetRepository.delete(asset);
        assetRepository.flush();
        auditTrail.log("fixed_asset.deleted", "FixedAsset", id,
                Map.of("asset_code", asset.getAssetCode(), "depreciation_rows", removed));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetDepreciationResponseDto> depreciations(Long assetId, LocalDate from, LocalDate to, Pageable pageable) {
        Specification<AssetDepreciation> spec = Specification
                .where(SpecificationUtil.<AssetDepreciation>equal("fixedAsset.id", assetId))
                .and(SpecificationUtil.dateBetween("depreciationDate", from, to));
        return depreciationRepository.findAll(spec, pageable).map(d -> mapper.toDepreciationDto(d, d.getFixedAsset()));
    }

    @Override
    @Transactional
    public AssetDepreciationResponseDto recordDepreciation(DepreciationRequestDto request) {
        FixedAsset asset = assetRepository.findByIdForUpdate(request.getAssetId())
                .orElseThrow(() -> new ResourceNotFoundException("Fixed asset", request.getAssetId()));
        LocalDate date = request.getDepreciationDate();
        if (!Boolean.TRUE.equals(asset.getIsActive()) || asset.getCondition() == FixedAssetCondition.DISPOSED) {
            throw new InvalidStateException("Asset " + asset.getAssetCode() + " is inactive or disposed.");
        }
        if (date.isBefore(asset.getPurchaseDate())) {
            throw new BadRequestException("The depreciation date cannot be before the purchase date.");
        }
        if (depreciationRepository.existsByFixedAssetIdAndDepreciationDateBetween(asset.getId(),
                DateUtil.startOfMonth(date), DateUtil.endOfMonth(date))) {
            throw new InvalidStateException("Depreciation for " + date.format(MONTH) + " is already recorded for " + asset.getAssetCode() + ".");
        }
        depreciationRepository.findTopByFixedAssetIdOrderByDepreciationDateDesc(asset.getId()).ifPresent(last -> {
            if (!date.isAfter(last.getDepreciationDate())) {
                throw new InvalidStateException("Depreciation is already recorded up to " + last.getDepreciationDate() + ".");
            }
        });
        long periods = depreciationRepository.countByFixedAssetId(asset.getId());
        BigDecimal amount = DepreciationCalculator.monthlyAmount(asset, periods);
        if (amount.signum() <= 0) {
            throw new InvalidStateException("Asset " + asset.getAssetCode() + " is fully depreciated.");
        }

        ChartOfAccount expense = asset.getExpenseAccount();
        ChartOfAccount accumulated = asset.getDepreciationAccount();
        String description = "Depreciation " + asset.getAssetCode() + " - " + date.format(MONTH);
        JournalEntry entry = postingService.createPosted(date, description, AccountingConstants.REF_DEPRECIATION, asset.getId(),
                List.of(PostingLine.debit(expense, amount, description), PostingLine.credit(accumulated, amount, description)));

        BigDecimal newAccumulated = MoneyUtil.add(asset.getAccumulatedDepreciation(), amount);
        asset.setAccumulatedDepreciation(newAccumulated);
        asset.setCurrentValue(DepreciationCalculator.netBookValue(asset));

        AssetDepreciation d = new AssetDepreciation();
        d.setFixedAsset(asset);
        d.setDepreciationDate(date);
        d.setDepreciationAmount(amount);
        d.setAccumulatedDepreciation(newAccumulated);
        d.setNetBookValue(asset.getCurrentValue());
        d.setJournalEntry(entry);
        d.setNotes(StringUtil.trimToNull(request.getNotes()));
        depreciationRepository.save(d);
        assetRepository.save(asset);

        auditTrail.log("fixed_asset.depreciated", "FixedAsset", asset.getId(),
                Map.of("amount", amount, "journal_number", entry.getJournalNumber(), "date", date.toString()));
        return mapper.toDepreciationDto(d, asset);
    }

    private FixedAsset find(Long id) {
        return assetRepository.findDetailedById(id).orElseThrow(() -> new ResourceNotFoundException("Fixed asset", id));
    }

    private void apply(FixedAsset asset, FixedAssetRequestDto request) {
        BigDecimal cost = MoneyUtil.round(request.getPurchaseCost());
        BigDecimal salvage = MoneyUtil.round(MoneyUtil.zeroIfNull(request.getSalvageValue()));
        if (salvage.compareTo(cost) > 0) {
            throw new BadRequestException("The salvage value cannot be more than the purchase cost.");
        }
        asset.setAssetCode(request.getAssetCode().trim());
        asset.setAssetName(request.getAssetName().trim());
        asset.setCategory(request.getCategory().trim());
        asset.setDescription(StringUtil.trimToNull(request.getDescription()));
        asset.setPurchaseDate(request.getPurchaseDate());
        asset.setPurchaseCost(cost);
        asset.setSalvageValue(salvage);
        asset.setUsefulLifeYears(request.getUsefulLifeYears());
        asset.setUsefulLifeMonths(request.getUsefulLifeMonths() == null ? 0 : request.getUsefulLifeMonths());
        asset.setDepreciationMethod(request.getDepreciationMethod());
        asset.setLocation(StringUtil.trimToNull(request.getLocation()));
        asset.setCondition(request.getCondition() == null ? FixedAssetCondition.GOOD : request.getCondition());
        asset.setSerialNumber(StringUtil.trimToNull(request.getSerialNumber()));
        asset.setSupplier(request.getSupplierId() == null ? null : supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", request.getSupplierId())));
        asset.setChartOfAccount(account(request.getChartOfAccountId(), ChartOfAccountAccountType.ASSET, "asset account"));
        asset.setDepreciationAccount(account(request.getDepreciationAccountId(), ChartOfAccountAccountType.ASSET,
                "accumulated depreciation account"));
        asset.setExpenseAccount(account(request.getExpenseAccountId(), ChartOfAccountAccountType.EXPENSE, "depreciation expense account"));
        asset.setIsActive(request.getIsActive() == null || request.getIsActive());
    }

    private ChartOfAccount account(Long id, ChartOfAccountAccountType type, String label) {
        ChartOfAccount a = chartOfAccountRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account", id));
        if (a.getAccountType() != type) {
            throw new BadRequestException("The " + label + " must be an "
                    + type.name().toLowerCase() + " account.");
        }
        if (!Boolean.TRUE.equals(a.getIsActive())) {
            throw new BadRequestException("Account " + a.getAccountCode() + " is inactive.");
        }
        return a;
    }
}
