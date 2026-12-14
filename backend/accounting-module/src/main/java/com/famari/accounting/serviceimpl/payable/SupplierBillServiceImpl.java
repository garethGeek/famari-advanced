package com.famari.accounting.serviceimpl.payable;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.payable.BillLineRequestDto;
import com.famari.accounting.dto.payable.PayableSummaryDto;
import com.famari.accounting.dto.payable.SupplierBillRequestDto;
import com.famari.accounting.dto.payable.SupplierBillResponseDto;
import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.entity.account.ChartOfAccount;
import com.famari.accounting.entity.payable.BillLineItem;
import com.famari.accounting.entity.payable.SupplierBill;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.mapper.payable.SupplierBillMapper;
import com.famari.accounting.mapper.payable.SupplierPaymentMapper;
import com.famari.accounting.repository.account.ChartOfAccountRepository;
import com.famari.accounting.repository.payable.PayableTotalsView;
import com.famari.accounting.repository.payable.SupplierBillRepository;
import com.famari.accounting.repository.payable.SupplierPaymentRepository;
import com.famari.accounting.service.journal.JournalPostingService;
import com.famari.accounting.service.payable.SupplierBillService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.JsonUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import com.famari.inventory.entity.supplier.Supplier;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierBillServiceImpl implements SupplierBillService {

    static final List<SupplierBillStatus> CLOSED = List.of(SupplierBillStatus.PAID, SupplierBillStatus.CANCELLED);

    private final SupplierBillRepository billRepository;
    private final SupplierPaymentRepository paymentRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final SupplierRepository supplierRepository;
    private final JournalPostingService postingService;
    private final SupplierBillMapper mapper;
    private final SupplierPaymentMapper paymentMapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierBillResponseDto> search(String search, SupplierBillStatus status, Long supplierId, boolean outstandingOnly,
                                                boolean overdueOnly, LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate today = DateUtil.today();
        Specification<SupplierBill> spec = Specification
                .where(SpecificationUtil.<SupplierBill>search(search, "billNumber", "supplierInvoiceNumber", "description", "supplier.name"))
                .and(SpecificationUtil.equal("status", status))
                .and(SpecificationUtil.equal("supplier.id", supplierId))
                .and(SpecificationUtil.dateBetween("billDate", from, to));
        if (outstandingOnly || overdueOnly) {
            spec = spec.and((root, query, cb) -> root.get("status").in(CLOSED).not());
        }
        if (overdueOnly) {
            spec = spec.and((root, query, cb) -> cb.lessThan(root.get("dueDate"), today));
        }
        return billRepository.findAll(spec, pageable).map(b -> mapper.toListDto(b, today));
    }

    @Override
    @Transactional(readOnly = true)
    public PayableSummaryDto summary() {
        LocalDate today = DateUtil.today();
        PayableTotalsView t = billRepository.openTotals(CLOSED, today, DateUtil.endOfWeek(today));
        return PayableSummaryDto.builder()
                .totalOutstanding(MoneyUtil.round(t.getTotalOutstanding()))
                .totalBills(t.getBillCount() == null ? 0 : t.getBillCount())
                .overdueAmount(MoneyUtil.round(t.getOverdueAmount()))
                .overdueCount(t.getOverdueCount() == null ? 0 : t.getOverdueCount())
                .thisMonthPaid(MoneyUtil.round(paymentRepository.sumAmountBetween(DateUtil.startOfMonth(today), DateUtil.endOfMonth(today))))
                .dueThisWeekAmount(MoneyUtil.round(t.getDueThisWeekAmount()))
                .dueThisWeekCount(t.getDueThisWeekCount() == null ? 0 : t.getDueThisWeekCount())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierBillResponseDto getById(Long id) {
        SupplierBill bill = billRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier bill", id));
        List<SupplierPaymentResponseDto> payments = paymentRepository.findBySupplierBillIdOrderByPaymentDateDescIdDesc(id)
                .stream().map(paymentMapper::toDto).toList();
        return mapper.toDto(bill, payments, DateUtil.today());
    }

    @Override
    @Transactional
    public SupplierBillResponseDto create(SupplierBillRequestDto request) {
        if (!request.getDueDate().isAfter(request.getBillDate())) {
            throw new BadRequestException("The due date must be after the bill date.");
        }
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", request.getSupplierId()));

        SupplierBill bill = new SupplierBill();
        bill.setBillNumber(nextNumber());
        bill.setSupplierInvoiceNumber(request.getSupplierInvoiceNumber().trim());
        bill.setSupplier(supplier);
        bill.setBillDate(request.getBillDate());
        bill.setDueDate(request.getDueDate());
        bill.setDescription(request.getDescription().trim());
        bill.setPurchaseOrderNumber(StringUtil.trimToNull(request.getPurchaseOrderNumber()));
        bill.setCreatedByUser(postingService.currentUser());

        BigDecimal subtotal = BigDecimal.ZERO;
        List<Map<String, Object>> json = new ArrayList<>();
        for (BillLineRequestDto line : request.getLineItems()) {
            ChartOfAccount account = chartOfAccountRepository.findById(line.getChartOfAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account", line.getChartOfAccountId()));
            if (!Boolean.TRUE.equals(account.getIsActive())) {
                throw new BadRequestException("Account " + account.getAccountCode() + " is inactive.");
            }
            BigDecimal lineTotal = MoneyUtil.multiply(line.getQuantity(), line.getUnitPrice());
            BillLineItem item = new BillLineItem();
            item.setSupplierBill(bill);
            item.setDescription(line.getDescription().trim());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(MoneyUtil.round(line.getUnitPrice()));
            item.setTotalAmount(lineTotal);
            item.setChartOfAccount(account);
            bill.getBillLineItems().add(item);
            subtotal = MoneyUtil.add(subtotal, lineTotal);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("description", item.getDescription());
            row.put("quantity", item.getQuantity());
            row.put("unit_price", item.getUnitPrice());
            row.put("total_amount", lineTotal);
            row.put("chart_of_account_id", account.getId());
            json.add(row);
        }
        BigDecimal tax = MoneyUtil.round(MoneyUtil.zeroIfNull(request.getTaxAmount()));
        BigDecimal total = MoneyUtil.add(subtotal, tax);
        if (total.signum() <= 0) {
            throw new BadRequestException("The bill total must be greater than zero.");
        }
        bill.setSubtotal(subtotal);
        bill.setTaxAmount(tax);
        bill.setTotalAmount(total);
        bill.setPaidAmount(MoneyUtil.round(BigDecimal.ZERO));
        bill.setOutstandingAmount(total);
        bill.setStatus(SupplierBillStatus.PENDING);
        bill.setLineItems(JsonUtil.toJson(json));
        billRepository.save(bill);

        auditTrail.log("supplier_bill.created", "SupplierBill", bill.getId(),
                Map.of("bill_number", bill.getBillNumber(), "total", total));
        return mapper.toDto(bill, List.of(), DateUtil.today());
    }

    private String nextNumber() {
        String prefix = AccountingConstants.BILL_PREFIX + DateUtil.today().getYear() + "-";
        String last = billRepository.findTopByBillNumberStartingWithOrderByBillNumberDesc(prefix)
                .map(SupplierBill::getBillNumber).orElse(null);
        return ReferenceNumberUtil.next(prefix, last, AccountingConstants.NUMBER_PADDING);
    }
}
