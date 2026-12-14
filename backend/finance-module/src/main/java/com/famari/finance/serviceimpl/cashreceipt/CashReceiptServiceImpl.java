package com.famari.finance.serviceimpl.cashreceipt;

import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.finance.constants.FinanceConstants;
import com.famari.finance.dto.cashreceipt.CashReceiptFilterDto;
import com.famari.finance.dto.cashreceipt.CashReceiptRequestDto;
import com.famari.finance.dto.cashreceipt.CashReceiptResponseDto;
import com.famari.finance.dto.cashreceipt.CashReceiptSummaryDto;
import com.famari.finance.entity.cashreceipt.CashReceipt;
import com.famari.finance.enums.cashreceipt.CashReceiptStatus;
import com.famari.finance.mapper.cashreceipt.CashReceiptMapper;
import com.famari.finance.repository.cashreceipt.CashReceiptRepository;
import com.famari.finance.service.cashreceipt.CashReceiptService;
import com.famari.finance.serviceimpl.related.RelatedRecordResolver;
import com.famari.finance.util.AuditDetails;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CashReceiptServiceImpl implements CashReceiptService {

    private static final String MODEL = "CashReceipt";

    private final CashReceiptRepository cashReceiptRepository;
    private final CashReceiptMapper cashReceiptMapper;
    private final RelatedRecordResolver resolver;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<CashReceiptResponseDto> search(CashReceiptFilterDto filter, Pageable pageable) {
        Specification<CashReceipt> spec = Specification.allOf(
                SpecificationUtil.search(filter.getSearch(), "receiptNumber", "receivedFrom", "referenceNumber"),
                SpecificationUtil.equal("paymentMethod", filter.getPaymentMethod()),
                SpecificationUtil.equal("status", filter.getStatus()),
                SpecificationUtil.equal("bankAccount.id", filter.getBankAccountId()),
                SpecificationUtil.dateBetween("receiptDate", filter.getDateFrom(), filter.getDateTo()));
        return cashReceiptRepository.findAll(spec, pageable).map(cashReceiptMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public CashReceiptResponseDto getById(Long id) {
        return cashReceiptMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public CashReceiptResponseDto create(CashReceiptRequestDto request) {
        CashReceipt receipt = new CashReceipt();
        receipt.setReceiptNumber(nextReceiptNumber());
        apply(receipt, request);
        cashReceiptRepository.save(receipt);
        auditTrail.log("cash_receipt.created", MODEL, receipt.getId(), AuditDetails.of(
                "receipt_number", receipt.getReceiptNumber(),
                "received_from", receipt.getReceivedFrom(),
                "amount", receipt.getAmount(),
                "payment_method", receipt.getPaymentMethod(),
                "status", receipt.getStatus()));
        return cashReceiptMapper.toDto(receipt);
    }

    @Override
    @Transactional
    public CashReceiptResponseDto update(Long id, CashReceiptRequestDto request) {
        CashReceipt receipt = find(id);
        BigDecimal oldAmount = receipt.getAmount();
        CashReceiptStatus oldStatus = receipt.getStatus();
        apply(receipt, request);
        cashReceiptRepository.save(receipt);
        auditTrail.log("cash_receipt.updated", MODEL, receipt.getId(), AuditDetails.of(
                "receipt_number", receipt.getReceiptNumber(),
                "old_amount", oldAmount,
                "amount", receipt.getAmount(),
                "old_status", oldStatus,
                "status", receipt.getStatus()));
        return cashReceiptMapper.toDto(receipt);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        CashReceipt receipt = find(id);
        auditTrail.log("cash_receipt.deleted", MODEL, receipt.getId(), AuditDetails.of(
                "receipt_number", receipt.getReceiptNumber(),
                "received_from", receipt.getReceivedFrom(),
                "amount", receipt.getAmount()));
        cashReceiptRepository.delete(receipt);
    }

    @Override
    @Transactional(readOnly = true)
    public CashReceiptSummaryDto summary() {
        LocalDate today = LocalDate.now();
        return CashReceiptSummaryDto.builder()
                .todayTotal(MoneyUtil.round(cashReceiptRepository.sumAmountBetweenExcludingStatus(
                        today, today, CashReceiptStatus.CANCELLED)))
                .monthTotal(MoneyUtil.round(cashReceiptRepository.sumAmountBetweenExcludingStatus(
                        DateUtil.startOfMonth(today), DateUtil.endOfMonth(today), CashReceiptStatus.CANCELLED)))
                .pendingCount(cashReceiptRepository.countByStatus(CashReceiptStatus.PENDING))
                .totalReceipts(cashReceiptRepository.count())
                .build();
    }

    private CashReceipt find(Long id) {
        return cashReceiptRepository.findWithBankAccountById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cash receipt", id));
    }

    private void apply(CashReceipt receipt, CashReceiptRequestDto request) {
        receipt.setReceiptDate(request.getReceiptDate());
        receipt.setReceivedFrom(request.getReceivedFrom().trim());
        receipt.setAmount(MoneyUtil.round(request.getAmount()));
        receipt.setPaymentMethod(request.getPaymentMethod());
        receipt.setBankAccount(resolver.bankAccount(request.getBankAccountId()));
        receipt.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        receipt.setStatus(request.getStatus());
        receipt.setDescription(StringUtil.trimToNull(request.getDescription()));
    }

    /** RCP-20261208-001 (the PHP create form's format; generated here, sequence per day). */
    private String nextReceiptNumber() {
        String prefix = FinanceConstants.RECEIPT_PREFIX + LocalDate.now().format(DateUtil.YYYYMMDD) + "-";
        String last = cashReceiptRepository.findTopByReceiptNumberStartingWithOrderByReceiptNumberDesc(prefix)
                .map(CashReceipt::getReceiptNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, FinanceConstants.RECEIPT_PADDING);
    }
}
