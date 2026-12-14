package com.famari.finance.controller.lookup;

import com.famari.common.constants.AppConstants;
import com.famari.common.constants.PermissionCode;
import com.famari.common.dto.LookupDto;
import com.famari.common.response.ListResponse;
import com.famari.common.security.RequiredPermission;
import com.famari.customer.enums.order.CustomerOrderStatus;
import com.famari.finance.service.lookup.FinanceLookupService;
import com.famari.trip.enums.trip.TripStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Trip / order dropdowns of the income, revenue and invoice forms (PHP: Trip::where('status','completed'),
 * Order::where('status','delivered') -> completed). code = status.
 */
@Tag(name = "Finance - Lookups")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.API_V1 + "/finance/lookups")
public class FinanceLookupController {

    private final FinanceLookupService lookupService;

    @Operation(summary = "Trips for finance dropdowns (default: completed; includeId always returned)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/trips")
    public ListResponse<LookupDto> trips(@RequestParam(defaultValue = "COMPLETED") TripStatus status,
                                         @RequestParam(required = false) Long includeId) {
        return ListResponse.success(lookupService.trips(status, includeId));
    }

    @Operation(summary = "Orders for finance dropdowns (default: completed; includeId always returned)")
    @RequiredPermission(PermissionCode.FINANCE_VIEW)
    @GetMapping("/orders")
    public ListResponse<LookupDto> orders(@RequestParam(defaultValue = "COMPLETED") CustomerOrderStatus status,
                                          @RequestParam(required = false) Long includeId) {
        return ListResponse.success(lookupService.orders(status, includeId));
    }
}
