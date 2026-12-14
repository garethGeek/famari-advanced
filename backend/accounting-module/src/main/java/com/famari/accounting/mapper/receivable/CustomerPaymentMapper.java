package com.famari.accounting.mapper.receivable;

import com.famari.accounting.dto.receivable.CustomerPaymentResponseDto;
import com.famari.accounting.entity.bank.BankAccount;
import com.famari.accounting.entity.receivable.CustomerInvoice;
import com.famari.accounting.entity.receivable.CustomerPayment;
import com.famari.customer.entity.customer.Customer;
import org.springframework.stereotype.Component;

/** CustomerPayment -> DTO. Call inside a transaction. */
@Component
public class CustomerPaymentMapper {

    public CustomerPaymentResponseDto toDto(CustomerPayment p) {
        Customer customer = p.getCustomer();
        CustomerInvoice invoice = p.getCustomerInvoice();
        BankAccount bank = p.getBankAccount();
        return CustomerPaymentResponseDto.builder()
                .id(p.getId())
                .paymentNumber(p.getPaymentNumber())
                .customerId(customer == null ? null : customer.getId())
                .customerName(customer == null ? null : customer.getName())
                .customerInvoiceId(invoice == null ? null : invoice.getId())
                .invoiceNumber(invoice == null ? null : invoice.getInvoiceNumber())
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
