package com.famari.inventory.dto.movement;

import com.famari.inventory.enums.movement.StockMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Record a stock movement (PHP inventory/movements/create form: Date, Item, Type, Quantity, Reference, Notes).
 * <ul>
 *   <li>IN: quantity &ge; 1, added to the stock.</li>
 *   <li>OUT: quantity &ge; 1, taken from the stock; refused when the stock is not enough.</li>
 *   <li>ADJUSTMENT: signed change (e.g. -3 after a count), not zero; the stock may not go below zero.</li>
 * </ul>
 */
@Getter
@Setter
@NoArgsConstructor
public class StockMovementRequestDto {

    @NotNull(message = "Item is required")
    private Long inventoryItemId;

    @NotNull(message = "Movement type is required")
    private StockMovementType type;

    @NotNull(message = "Quantity is required")
    private Integer quantity;

    /** Cannot be in the future. */
    @NotNull(message = "Date is required")
    private LocalDate movementDate;

    @Size(max = 255, message = "Reference may not be longer than 255 characters")
    private String reference;

    @Size(max = 2000, message = "Notes may not be longer than 2000 characters")
    private String notes;

    @DecimalMin(value = "0.00", message = "Unit cost cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Unit cost must have at most 8 digits and 2 decimals")
    private BigDecimal unitCost;
}
