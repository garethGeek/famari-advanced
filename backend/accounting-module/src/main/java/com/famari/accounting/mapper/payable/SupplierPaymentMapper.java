package com.famari.accounting.mapper.payable;

import com.famari.accounting.dto.payable.SupplierPaymentResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.payable.SupplierBill;
import com.famari.accounting.entity.payable.SupplierPayment;
import com.famari.inventory.entity.supplier.Supplier;
import org.springframework.stereotype.Component;

/** SupplierPayment -> DTO. Call inside a transaction. */
@Component
public class SupplierPaymentMapper {

    public SupplierPaymentResponseDto toDto(SupplierPayment p) {
        Supplier supplier = p.getSupplier();
        SupplierBill bill = p.getSupplierBill();
        BankAccount bank = p.getBankAccount();
        return SupplierPaymentResponseDto.builder()
                .id(p.getId())
                .paymentNumber(p.getPaymentNumber())
                .supplierId(supplier == null ? null : supplier.getId())
                .supplierName(supplier == null ? null : supplier.getName())
                .supplierBillId(bill == null ? null : bill.getId())
                .billNumber(bill == null ? null : bill.getBillNumber())
                .paymentDate(p.getPaymentDate())
                .amount(p.getAmount())
                .paymentMethod(p.getPaymentMethod())
                .referenceNumber(p.getReferenceNumber())
                .bankAccountId(bank == null ? null : bank.getId())
                .bankAccountName(bank == null ? null : bank.getAccountName())
                .notes(p.getNotes())
                .currency(p.getCurrency())
                .exchangeRate(p.getExchangeRate())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
