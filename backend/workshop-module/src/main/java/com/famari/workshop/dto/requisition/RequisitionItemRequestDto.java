package com.famari.workshop.dto.requisition;

import com.famari.common.util.StringUtil;
import com.famari.workshop.util.requisition.RequisitionWorkflow;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One requisition line (PHP items.* validation). Either pick an existing inventory item
 * (inventoryItemId) or type the name of a new one (newInventoryName), which is then created
 * in inventory. Unit price always comes from the inventory item.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequisitionItemRequestDto {

    private Long inventoryItemId;

    @Size(max = 255, message = "New inventory item name must have at most 255 characters")
    private String newInventoryName;

    /** Free-text name; ignored when an inventory item is resolved (kept for API compatibility). */
    @Size(max = 255, message = "Item name must have at most 255 characters")
    private String itemName;

    private String description;

    @NotBlank(message = "Item type is required")
    @Pattern(regexp = RequisitionWorkflow.ITEM_TYPE_PATTERN, message = "Item type must be one of spare_part, material, supply, other")
    private String itemType;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Max(value = 1_000_000, message = "Quantity is too large")
    private Integer quantity;

    /** Defaults to the inventory unit of measure, then "pcs". */
    @Size(max = 50, message = "Unit must have at most 50 characters")
    private String unit;

    private String remarks;

    /** PHP: "Please select an inventory item or enter a new inventory item name." */
    @JsonIgnore
    @AssertTrue(message = "Please select an inventory item or enter a new inventory item name.")
    public boolean isInventoryItemProvided() {
        return inventoryItemId != null || StringUtil.hasText(newInventoryName);
    }
}
