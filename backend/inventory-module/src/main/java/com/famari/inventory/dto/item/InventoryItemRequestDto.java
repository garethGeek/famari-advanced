package com.famari.inventory.dto.item;

import com.famari.inventory.constants.InventoryConstants;
import com.famari.inventory.enums.item.InventoryItemStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Create/update an inventory item (PHP inventory/items/create and edit forms: Item Code, Item Name,
 * Category, Unit Price, Quantity, Description, plus the other inventory_items columns).
 * Changing quantityInStock on update records a stock ADJUSTMENT movement.
 */
@Getter
@Setter
@NoArgsConstructor
public class InventoryItemRequestDto {

    /** "Item Code" in the PHP screens. */
    @NotBlank(message = "Item code is required")
    @Size(max = 100, message = "Item code may not be longer than 100 characters")
    private String sku;

    @NotBlank(message = "Item name is required")
    @Size(max = 255, message = "Item name may not be longer than 255 characters")
    private String name;

    @Size(max = 5000, message = "Description may not be longer than 5000 characters")
    private String description;

    @Size(max = 100, message = "Category may not be longer than 100 characters")
    private String category;

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity cannot be negative")
    @Max(value = InventoryConstants.MAX_QUANTITY, message = "Quantity is too large")
    private Integer quantityInStock = 0;

    @NotNull(message = "Minimum stock level is required")
    @PositiveOrZero(message = "Minimum stock level cannot be negative")
    @Max(value = InventoryConstants.MAX_QUANTITY, message = "Minimum stock level is too large")
    private Integer minimumStockLevel = 0;

    /** Optional; when set it must be at least the minimum stock level. */
    @Positive(message = "Maximum stock level must be greater than zero")
    @Max(value = InventoryConstants.MAX_QUANTITY, message = "Maximum stock level is too large")
    private Integer maximumStockLevel;

    @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have at most 8 digits and 2 decimals")
    private BigDecimal unitPrice;

    @Size(max = 50, message = "Unit of measure may not be longer than 50 characters")
    private String unitOfMeasure;

    @Size(max = 255, message = "Location may not be longer than 255 characters")
    private String location;

    /** Defaults to ACTIVE. */
    private InventoryItemStatus status;

    /** suppliers.id, optional. */
    private Long supplierId;
}
