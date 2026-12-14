package com.famari.dashboard.service.dashboard;

import com.famari.dashboard.dto.dashboard.DashboardSummaryResponseDto;

/**
 * Dashboard KPIs (PHP DashboardController@index, the numeric part of $stats).
 */
public interface DashboardSummaryService {

    /** Every dashboard figure, computed with aggregate queries (today and the current calendar month). */
    DashboardSummaryResponseDto getSummary();
}
