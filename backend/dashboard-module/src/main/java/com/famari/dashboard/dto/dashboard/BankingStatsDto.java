package com.famari.dashboard.dto.dashboard;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Bank and cash (PHP stats: total_bank_balance, total_cash_on_hand, today_bank_transactions).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankingStatsDto {

    /** Current balance of active bank accounts (all currencies added as stored, as in PHP). */
    private BigDecimal totalBankBalance;
    /** Cash receipts of this month (PHP uses them as cash on hand). */
    private BigDecimal cashOnHand;
    private long todayBankTransactions;
}
