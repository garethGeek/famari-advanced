package com.famari.finance.entity.expense;

import com.famari.common.entity.BaseEntity;
import com.famari.finance.enums.expense.ExpensePaymentMethod;
import com.famari.fleet.entity.vehicle.Vehicle;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "expenses" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "expenses",
    indexes = {
        @Index(name = "expenses_vehicle_id_foreign", columnList = "vehicle_id")
    })
public class Expense extends BaseEntity {

    @Column(name = "category", nullable = false, length = 255)
    private String category;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "receipt_number", length = 255)
    private String receiptNumber;

    @Column(name = "vendor", length = 255)
    private String vendor;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 50)
    private ExpensePaymentMethod paymentMethod;
}
