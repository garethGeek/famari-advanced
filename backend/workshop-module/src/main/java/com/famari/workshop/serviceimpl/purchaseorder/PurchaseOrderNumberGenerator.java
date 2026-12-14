package com.famari.workshop.serviceimpl.purchaseorder;

import com.famari.common.util.DateUtil;
import com.famari.common.util.ReferenceNumberUtil;
import com.famari.workshop.entity.purchaseorder.PurchaseOrder;
import com.famari.workshop.repository.purchaseorder.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * PO numbers PO-yyyyMM-0001, restarting every month (PHP PurchaseOrder::generatePONumber).
 * A concurrent duplicate is rejected by the unique index (409) and can be retried.
 */
@Component
@RequiredArgsConstructor
public class PurchaseOrderNumberGenerator {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public String next() {
        String prefix = "PO-" + DateUtil.today().format(DateUtil.YYYYMM) + "-";
        String last = purchaseOrderRepository.findTopByPoNumberStartingWithOrderByPoNumberDesc(prefix)
                .map(PurchaseOrder::getPoNumber)
                .orElse(null);
        return ReferenceNumberUtil.next(prefix, last, 4);
    }
}
