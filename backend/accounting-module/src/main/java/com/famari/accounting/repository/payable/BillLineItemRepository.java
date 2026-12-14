package com.famari.accounting.repository.payable;

import com.famari.accounting.entity.payable.BillLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface BillLineItemRepository extends JpaRepository<BillLineItem, Long>, JpaSpecificationExecutor<BillLineItem> {
}
