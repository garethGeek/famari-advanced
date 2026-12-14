package com.famari.accounting.serviceimpl.payable;

import com.famari.accounting.constants.AccountingConstants;
import com.famari.accounting.dto.payable.SupplierPaymentRequestDto;
import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.payable.SupplierBill;
import com.famari.accounting.entity.payable.SupplierPayment;
import com.famari.accounting.enums.payable.SupplierBillStatus;
import com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod;
import com.famari.accounting.mapper.payable.SupplierPaymentMapper;
import com.famari.accounting.repository.bank.BankAccountRepository;
import com.famari.accounting.repository.currency.CurrencyRepository;
import com.famari.accounting.repository.payable.SupplierBillRepository;
import com.famari.accounting.repository.payable.SupplierPaymentRepository;
import com.famari.accounting.service.payable.SupplierPaymentService;
import com.famari.common.audit.AuditTrail;
import com.famari.common.exception.BadRequestException;
import com.famari.common.exception.InvalidStateException;
import com.famari.common.exception.ResourceNotFoundException;
import com.famari.common.util.DateUtil;
import com.famari.common.util.MoneyUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.common.util.SpecificationUtil;
import com.famari.common.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierPaymentServiceImpl implements SupplierPaymentService {

    private final SupplierPaymentRepository paymentRepository;
    private final SupplierBillRepository billRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CurrencyRepository currencyRepository;
    private final SupplierPaymentMapper mapper;
    private final AuditTrail auditTrail;

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierPaymentResponseDto> search(String search, Long supplierId, Long billId, SupplierPaymentPaymentMethod method,
                                                   LocalDate from, LocalDate to, Pageable pageable) {
        Specification<SupplierPayment> spec = Specification
                .where(SpecificationUtil.<SupplierPayment>search(search, "paymentNumber", "referenceNumber", "supplier.name"))
                .and(SpecificationUtil.equal("supplier.id", supplierId))
                .and(SpecificationUtil.equal("supplierBill.id", billId))
                .and(SpecificationUtil.equal("paymentMethod", method))
                .and(SpecificationUtil.dateBetween("paymentDate", from, to));
        return paymentRepository.findAll(spec, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierPaymentResponseDto getById(Long id) {
        return mapper.toDto(paymentRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier payment", id)));
    }

    @Override
    @Transactional
    public SupplierPaymentResponseDto create(SupplierPaymentRequestDto request) {
        SupplierBill bill = billRepository.findByIdForUpdate(request.getSupplierBillId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier bill", request.getSupplierBillId()));
        if (bill.getStatus() == SupplierBillStatus.PAID || bill.getStatus() == SupplierBillStatus.CANCELLED) {
            throw new InvalidStateException("Bill " + bill.getBillNumber() + " is "
                    + bill.getStatus().name().toLowerCase() + " and cannot take payments.");
        }
        BigDecimal amount = MoneyUtil.round(request.getAmount());
        BigDecimal outstanding = MoneyUtil.round(bill.getOutstandingAmount());
        if (amount.compareTo(outstanding) > 0) {
            throw new BadRequestException("The payment (" + amount + ") is more than the outstanding amount (" + outstanding + ").");
        }
        BankAccount bankAccount = null;
        if (request.getBankAccountId() != null) {
            bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank account", request.getBankAccountId()));
        }

        SupplierPayment payment = new SupplierPayment();
        payment.setSupplier(bill.getSupplier());
        payment.setSupplierBill(bill);
        payment.setPaymentNumber(nextNumber());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setAmount(amount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(StringUtil.trimToNull(request.getReferenceNumber()));
        payment.setBankAccount(bankAccount);
        payment.setNotes(StringUtil.trimToNull(request.getNotes()));
        payment.setCurrency(bankAccount != null ? bankAccount.getCurrency()
                : currencyRepository.findFirstByIsBaseCurrencyTrue().map(c -> c.getCurrencyCode()).orElse("TZS"));
        payment.setExchangeRate(BigDecimal.ONE);
        paymentRepository.save(payment);

        BigDecimal newOutstanding = MoneyUtil.subtract(outstanding, amount);
        bill.setPaidAmount(MoneyUtil.add(bill.getPaidAmount(), amount));
        bill.setOutstandingAmount(newOutstanding);
        bill.setStatus(newOutstanding.signum() <= 0 ? SupplierBillStatus.PAID : SupplierBillStatus.PARTIAL);

        auditTrail.log("supplier_payment.created", "SupplierPayment", payment.getId(),
                Map.of("payment_number", payment.getPaymentNumber(), "bill_number", bill.getBillNumber(), "amount", amount));
        return mapper.toDto(payment);
    }

    private String nextNumber() {
        String prefix = AccountingConstants.SUPPLIER_PAYMENT_PREFIX + DateUtil.today().getYear() + "-";
        String last = paymentRepository.findTopByPaymentNumberStartingWithOrderByPaymentNumberDesc(prefix)
                .map(SupplierPayment::getPaymentNumber).orElse(null);
        return ReferenceNumberUtil.next(prefix, last, AccountingConstants.NUMBER_PADDING);
    }
}
