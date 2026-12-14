package com.famari.accounting.repository.receivable;

import com.famari.accounting.entity.receivable.InvoiceLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceLineItemRepository extends JpaRepository<InvoiceLineItem, Long>, JpaSpecificationExecutor<InvoiceLineItem> {
}
