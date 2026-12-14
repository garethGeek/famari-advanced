package com.famari.accounting.serviceimpl.account;

import com.famari.accounting.dto.account.ChartOfAccountRequestDto;
import com.famari.accounting.dto.account.ChartOfAccountResponseDto;
import com.famari.accounting.dto.account.ChartOfAccountSummaryDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.enums.account.ChartOfAccountAccountSubtype;
import com.famari.accounting.enums.account.ChartOfAccountAccountType;
import com.famari.accounting.mapper.account.ChartOfAccountMapper;
import com.famari.accounting.repository.account.AccountTypeTotalView;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.journal.JournalEntryDetailRepository;
import com.famari.accounting.service.account.ChartOfAccountService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.dto.LookupDto;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.DataInUseException;
import com.famari.common.exception.DuplicateResourceException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChartOfAccountServiceImpl implements ChartOfAccountService {

    /** Subtypes allowed for each account type (chart_of_accounts.account_subtype enum). */
    private static final Map<ChartOfAccountAccountType, Set<ChartOfAccountAccountSubtype>> SUBTYPES = Map.of(
            ChartOfAccountAccountType.ASSET, EnumSet.of(ChartOfAccountAccountSubtype.CURRENT_ASSET, ChartOfAccountAccountSubtype.FIXED_ASSET),
            ChartOfAccountAccountType.LIABILITY, EnumSet.of(ChartOfAccountAccountSubtype.CURRENT_LIABILITY, ChartOfAccountAccountSubtype.LONG_TERM_LIABILITY),
            ChartOfAccountAccountType.EQUITY, EnumSet.of(ChartOfAccountAccountSubtype.EQUITY),
            ChartOfAccountAccountType.REVENUE, EnumSet.of(ChartOfAccountAccountSubtype.OPERATING_REVENUE, ChartOfAccountAccountSubtype.OTHER_REVENUE),
            ChartOfAccountAccountType.EXPENSE, EnumSet.of(ChartOfAccountAccountSubtype.OPERATING_EXPENSE, ChartOfAccountAccountSubtype.OTHER_EXPENSE,
                    ChartOfAccountAccountSubtype.COST_OF_GOODS_SOLD));

    private final ChartOfAccountRepository chartOfAccountRepository;
    private final JournalEntryDetailRepository journalEntryDetailRepository;
    private final BankAccountRepository bankAccountRepository;
    private final ChartOfAccountMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<ChartOfAccountResponseDto> search(String search, ChartOfAccountAccountType accountType,
                                                  ChartOfAccountAccountSubtype accountSubtype, Boolean isActive,
                                                  Long parentAccountId, Pageable pageable) {
        Specification<ChartOfAccount> spec = Specification
                .where(SpecificationUtil.<ChartOfAccount>search(search, "accountCode", "accountName", "description"))
                .and(SpecificationUtil.equal("accountType", accountType))
                .and(SpecificationUtil.equal("accountSubtype", accountSubtype))
                .and(SpecificationUtil.isTrue("isActive", isActive))
                .and(SpecificationUtil.equal("parentAccount.id", parentAccountId));
        return chartOfAccountRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupDto> lookup(ChartOfAccountAccountType accountType, ChartOfAccountAccountSubtype accountSubtype,
                                  boolean activeOnly, boolean topLevelOnly) {
        Specification<ChartOfAccount> spec = Specification
                .where(SpecificationUtil.<ChartOfAccount>equal("accountType", accountType))
                .and(SpecificationUtil.equal("accountSubtype", accountSubtype))
                .and(SpecificationUtil.isTrue("isActive", activeOnly ? Boolean.TRUE : null));
        if (topLevelOnly) {
            spec = spec.and((root, query, cb) -> cb.isNull(root.get("parentAccount")));
        }
        return chartOfAccountRepository.findAll(spec, Sort.by("accountCode")).stream().map(mapper::toLookup).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChartOfAccountSummaryDto summary() {
        Map<ChartOfAccountAccountType, BigDecimal> totals = new EnumMap<>(ChartOfAccountAccountType.class);
        long count = 0;
        for (AccountTypeTotalView row : chartOfAccountRepository.sumBalancesByType()) {
            totals.put(row.getAccountType(), MoneyUtil.round(row.getTotal()));
            count += row.getAccountCount() == null ? 0 : row.getAccountCount();
        }
        return ChartOfAccountSummaryDto.builder()
                .totalAssets(total(totals, ChartOfAccountAccountType.ASSET))
                .totalLiabilities(total(totals, ChartOfAccountAccountType.LIABILITY))
                .totalEquity(total(totals, ChartOfAccountAccountType.EQUITY))
                .totalRevenue(total(totals, ChartOfAccountAccountType.REVENUE))
                .totalExpenses(total(totals, ChartOfAccountAccountType.EXPENSE))
                .totalAccounts(count)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ChartOfAccountResponseDto getById(Long id) {
        return mapper.toDto(chartOfAccountRepository.findWithParentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id)));
    }

    @Override
    @Transactional
    public ChartOfAccountResponseDto create(ChartOfAccountRequestDto request) {
        String code = request.getAccountCode().trim();
        if (chartOfAccountRepository.existsByAccountCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("The account code has already been taken.");
        }
        ChartOfAccountAccountSubtype subtype = resolveSubtype(request.getAccountType(), request.getAccountSubtype());
        BigDecimal opening = MoneyUtil.round(request.getOpeningBalance());

        ChartOfAccount account = new ChartOfAccount();
        account.setAccountCode(code);
        account.setAccountName(request.getAccountName().trim());
        account.setAccountType(request.getAccountType());
        account.setAccountSubtype(subtype);
        account.setParentAccount(resolveParent(request.getParentAccountId(), request.getAccountType(), null));
        account.setDescription(StringUtil.trimToNull(request.getDescription()));
        account.setOpeningBalance(opening);
        account.setCurrentBalance(opening);
        account.setIsActive(request.getIsActive() == null || request.getIsActive());
        account.setIsSystemAccount(false);
        chartOfAccountRepository.save(account);

        auditTrail.log("account.created", "ChartOfAccount", account.getId(),
                Map.of("account_code", code, "account_name", account.getAccountName(), "opening_balance", opening));
        return mapper.toDto(account);
    }

    @Override
    @Transactional
    public ChartOfAccountResponseDto update(Long id, ChartOfAccountRequestDto request) {
        ChartOfAccount account = chartOfAccountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        String code = request.getAccountCode().trim();
        if (chartOfAccountRepository.existsByAccountCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceException("The account code has already been taken.");
        }
        boolean typeChanged = account.getAccountType() != request.getAccountType();
        if (Boolean.TRUE.equals(account.getIsSystemAccount()) && (typeChanged || !account.getAccountCode().equalsIgnoreCase(code))) {
            throw new InvalidStateException("The code and type of a system account cannot be changed.");
        }
        if (typeChanged) {
            if (journalEntryDetailRepository.existsByAccountId(id)) {
                throw new InvalidStateException("The account type cannot be changed because the account has journal entries.");
            }
            if (chartOfAccountRepository.existsByParentAccountId(id)) {
                throw new InvalidStateException("The account type cannot be changed because the account has sub-accounts.");
            }
        }
        ChartOfAccountAccountSubtype subtype = resolveSubtype(request.getAccountType(), request.getAccountSubtype());
        BigDecimal oldOpening = MoneyUtil.round(account.getOpeningBalance());
        BigDecimal newOpening = request.getOpeningBalance() == null ? oldOpening : MoneyUtil.round(request.getOpeningBalance());

        account.setAccountCode(code);
        account.setAccountName(request.getAccountName().trim());
        account.setAccountType(request.getAccountType());
        account.setAccountSubtype(subtype);
        account.setParentAccount(resolveParent(request.getParentAccountId(), request.getAccountType(), id));
        account.setDescription(StringUtil.trimToNull(request.getDescription()));
        // The current balance moves by the change of the opening balance (posted movements are kept)
        account.setCurrentBalance(MoneyUtil.add(account.getCurrentBalance(), MoneyUtil.subtract(newOpening, oldOpening)));
        account.setOpeningBalance(newOpening);
        if (request.getIsActive() != null) {
            account.setIsActive(request.getIsActive());
        }
        chartOfAccountRepository.save(account);

        auditTrail.log("account.updated", "ChartOfAccount", account.getId(),
                Map.of("account_code", code, "account_name", account.getAccountName(), "opening_balance", newOpening));
        return mapper.toDto(account);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ChartOfAccount account = chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        if (Boolean.TRUE.equals(account.getIsSystemAccount())) {
            throw new InvalidStateException("System accounts cannot be deleted.");
        }
        if (chartOfAccountRepository.existsByParentAccountId(id)) {
            throw new DataInUseException("The account has sub-accounts. Delete or move them first.");
        }
        if (journalEntryDetailRepository.existsByAccountId(id)) {
            throw new DataInUseException("The account has journal entries and cannot be deleted. Deactivate it instead.");
        }
        if (bankAccountRepository.existsByChartOfAccountId(id)) {
            throw new DataInUseException("The account is linked to a bank account and cannot be deleted.");
        }
        auditTrail.log("account.deleted", "ChartOfAccount", account.getId(),
                Map.of("account_code", account.getAccountCode(), "account_name", account.getAccountName()));
        chartOfAccountRepository.delete(account);
        chartOfAccountRepository.flush();
    }

    /** The given subtype (checked against the type) or the usual subtype of the type. */
    private static ChartOfAccountAccountSubtype resolveSubtype(ChartOfAccountAccountType type, ChartOfAccountAccountSubtype subtype) {
        if (subtype == null) {
            return switch (type) {
                case ASSET -> ChartOfAccountAccountSubtype.CURRENT_ASSET;
                case LIABILITY -> ChartOfAccountAccountSubtype.CURRENT_LIABILITY;
                case EQUITY -> ChartOfAccountAccountSubtype.EQUITY;
                case REVENUE -> ChartOfAccountAccountSubtype.OPERATING_REVENUE;
                case EXPENSE -> ChartOfAccountAccountSubtype.OPERATING_EXPENSE;
            };
        }
        if (!SUBTYPES.get(type).contains(subtype)) {
            throw new BadRequestException("Subtype " + StringUtil.humanize(subtype.name()) + " does not belong to account type "
                    + StringUtil.humanize(type.name()) + ".");
        }
        return subtype;
    }

    /** Parent must exist, have the same type and not create a loop. */
    private ChartOfAccount resolveParent(Long parentId, ChartOfAccountAccountType type, Long selfId) {
        if (parentId == null) {
            return null;
        }
        if (Objects.equals(parentId, selfId)) {
            throw new BadRequestException("An account cannot be its own parent.");
        }
        ChartOfAccount parent = chartOfAccountRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent account", parentId));
        if (parent.getAccountType() != type) {
            throw new BadRequestException("The parent account must be of the same type (" + StringUtil.humanize(type.name()) + ").");
        }
        if (selfId != null) {
            Set<Long> seen = new HashSet<>();
            for (ChartOfAccount p = parent; p != null && seen.add(p.getId()); p = p.getParentAccount()) {
                if (Objects.equals(p.getId(), selfId)) {
                    throw new BadRequestException("The parent account cannot be one of the account's own sub-accounts.");
                }
            }
        }
        return parent;
    }

    private static BigDecimal total(Map<ChartOfAccountAccountType, BigDecimal> totals, ChartOfAccountAccountType type) {
        return totals.getOrDefault(type, BigDecimal.ZERO.setScale(MoneyUtil.SCALE));
    }
}
