package com.famari.workshop.dto.sparepart;

import com.famari.workshop.enums.sparepart.SparePartStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Create or edit a spare part (PHP MaintenanceWorkflowController::storePart). PHP form fields are mapped to
 * the real columns: manufacturer -> brand, compatible_vehicles -> modelCompatibility,
 * minimum_stock_level -> minimumStock, is_active -> status.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SparePartRequestDto {

    @NotBlank(message = "Part number is required")
    @Size(max = 255, message = "Part number may not be longer than 255 characters")
    private String partNumber;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name may not be longer than 255 characters")
    private String name;

    @Size(max = 10000, message = "Description may not be longer than 10000 characters")
    private String description;

    /** engine, transmission, brakes, suspension, electrical, body, fluids, filters, belts, tires, other. */
    @NotBlank(message = "Category is required")
    @Size(max = 255, message = "Category may not be longer than 255 characters")
    private String category;

    @Size(max = 255, message = "Supplier may not be longer than 255 characters")
    private String supplier;

    /** Manufacturer. */
    @Size(max = 255, message = "Manufacturer may not be longer than 255 characters")
    private String brand;

    /** Compatible vehicle models. */
    @Size(max = 255, message = "Compatible vehicles may not be longer than 255 characters")
    private String modelCompatibility;

    @NotNull(message = "Unit cost is required")
    @DecimalMin(value = "0", message = "Unit cost may not be negative")
    @Digits(integer = 8, fraction = 2, message = "Unit cost may have at most 8 digits and 2 decimals")
    private BigDecimal unitCost;

    /** Opening stock: required when creating, ignored when editing (use adjust-stock). */
    @Min(value = 0, message = "Stock quantity may not be negative")
    private Integer stockQuantity;

    @NotNull(message = "Minimum stock level is required")
    @Min(value = 1, message = "Minimum stock level must be at least 1")
    private Integer minimumStock;

    @Size(max = 255, message = "Location may not be longer than 255 characters")
    private String location;

    /** piece, set, kit, liter, gallon, meter, foot, kg, lb. */
    @Size(max = 50, message = "Unit may not be longer than 50 characters")
    private String unit;

    /** Months. */
    @Min(value = 0, message = "Warranty period may not be negative")
    private Integer warrantyPeriod;

    private Boolean isCritical;

    /** Defaults to ACTIVE. */
    private SparePartStatus status;
}
