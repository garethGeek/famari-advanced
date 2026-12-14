package com.famari.finance.service.lookup;

import com.famari.common.dto.LookupDto;
import com.famari.customer.enums.order.CustomerOrderStatus;
import com.famari.trip.enums.trip.TripStatus;
import java.util.List;

/**
 * Trip and order dropdowns of the finance forms (the shared LookupService has none).
 */
public interface FinanceLookupService {

    /** Trips with the given status (PHP: completed); includeId is always kept so an edit form shows its value. */
    List<LookupDto> trips(TripStatus status, Long includeId);

    /** Orders with the given status (PHP intent: completed); includeId is always kept. */
    List<LookupDto> orders(CustomerOrderStatus status, Long includeId);
}
