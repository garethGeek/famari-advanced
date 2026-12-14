package com.famari.finance.mapper.expense;

import com.famari.common.util.StringUtil;
import com.famari.finance.dto.expense.ExpenseResponseDto;
import com.famari.finance.entity.expense.Expense;
import com.famari.finance.mapper.related.RelatedRecordMapper;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Expense entity -> DTO. Call inside a transaction (vehicle is lazy).
 */
@Component
@RequiredArgsConstructor
public class ExpenseMapper {

    /** Expense::getCategoryDisplayAttribute. */
    private static final Map<String, String> CATEGORY_LABELS = Map.of(
            "fuel", "Fuel",
            "maintenance", "Maintenance",
            "insurance", "Insurance",
            "registration", "Registration",
            "tolls", "Tolls",
            "parking", "Parking",
            "office", "Office Supplies",
            "utilities", "Utilities",
            "salaries", "Salaries",
            "other", "Other");

    private final RelatedRecordMapper related;

    public ExpenseResponseDto toDto(Expense expense) {
        return ExpenseResponseDto.builder()
                .id(expense.getId())
                .category(expense.getCategory())
                .categoryLabel(categoryLabel(expense.getCategory()))
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .expenseDate(expense.getExpenseDate())
                .vehicleId(expense.getVehicle() != null ? expense.getVehicle().getId() : null)
                .vehicleLabel(expense.getVehicle() != null ? RelatedRecordMapper.vehicleLabel(expense.getVehicle()) : null)
                .vehicle(related.toVehicle(expense.getVehicle()))
                .receiptNumber(expense.getReceiptNumber())
                .vendor(expense.getVendor())
                .paymentMethod(expense.getPaymentMethod())
                .createdAt(expense.getCreatedAt())
                .createdBy(expense.getCreatedBy())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

    /** "office" -> "Office Supplies"; unknown values are capitalised (PHP ucfirst). */
    public static String categoryLabel(String category) {
        if (StringUtil.isBlank(category)) {
            return category;
        }
        String label = CATEGORY_LABELS.get(category.trim().toLowerCase());
        return label != null ? label : Character.toUpperCase(category.charAt(0)) + category.substring(1);
    }
}
