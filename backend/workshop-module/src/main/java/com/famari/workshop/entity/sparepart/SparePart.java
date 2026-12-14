package com.famari.workshop.entity.sparepart;

import com.famari.common.entity.BaseEntity;
import com.famari.workshop.enums.sparepart.SparePartStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table "spare_parts" (ported from the PHP/MySQL schema).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "spare_parts")
public class SparePart extends BaseEntity {

    @Column(name = "part_number", nullable = false, unique = true, length = 255)
    private String partNumber;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "category", nullable = false, length = 255)
    private String category;

    @Column(name = "brand", length = 255)
    private String brand;

    @Column(name = "model_compatibility", length = 255)
    private String modelCompatibility;

    @Column(name = "unit_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "minimum_stock", nullable = false)
    private Integer minimumStock = 1;

    @Column(name = "supplier", length = 255)
    private String supplier;

    @Column(name = "location", length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private SparePartStatus status = SparePartStatus.ACTIVE;

    /** Unit of measure (piece, set, liter...): PHP create form field "unit"; column added in the port. */
    @Column(name = "unit", length = 50)
    private String unit;

    /** Warranty period in months: PHP create form field "warranty_period"; column added in the port. */
    @Column(name = "warranty_period")
    private Integer warrantyPeriod;

    /** Part needing special handling: PHP create form field "is_critical"; column added in the port. */
    @Column(name = "is_critical")
    private Boolean isCritical = false;
}
