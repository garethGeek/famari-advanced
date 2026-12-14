package com.famari.dashboard.repository.dashboard;

import com.famari.dashboard.util.DateRange;
import com.famari.workshop.enums.request.MaintenanceRequestStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Workshop, fuel and stock aggregates for the dashboard
 * (entities MaintenanceRequest, FuelRecord, InventoryItem, SparePart).
 */
@Repository
public class OperationsStatsRepository extends AggregateQuerySupport {

    /** Items, low-stock items, out-of-stock items and stock value of one stock table. */
    public record StockTotals(long items, long lowStock, long outOfStock, BigDecimal value) {
    }

    public long countMaintenanceRequests(MaintenanceRequestStatus status) {
        return count("select count(r) from MaintenanceRequest r where r.status = :status", Map.of("status", status));
    }

    /** Litres of fuel records dated in the period. */
    public BigDecimal sumFuelLiters(DateRange period) {
        return sum("""
                select coalesce(sum(f.liters), 0) from FuelRecord f
                where f.fuelDate between :periodStart and :periodEnd
                """, Map.of("periodStart", period.from(), "periodEnd", period.to()));
    }

    /** Inventory items (PHP InventoryItem::lowStock scope: quantity_in_stock <= minimum_stock_level). */
    public StockTotals inventoryItemTotals() {
        return stockTotals(row("""
                select count(i),
                       coalesce(sum(case when i.quantityInStock <= i.minimumStockLevel then 1 else 0 end), 0),
                       coalesce(sum(case when i.quantityInStock <= 0 then 1 else 0 end), 0),
                       coalesce(sum(i.quantityInStock * i.unitPrice), 0)
                from InventoryItem i
                """, Map.of()));
    }

    /** Workshop spare parts (PHP SparePart::lowStock scope: stock_quantity <= minimum_stock). */
    public StockTotals sparePartTotals() {
        return stockTotals(row("""
                select count(p),
                       coalesce(sum(case when p.stockQuantity <= p.minimumStock then 1 else 0 end), 0),
                       coalesce(sum(case when p.stockQuantity <= 0 then 1 else 0 end), 0),
                       coalesce(sum(p.stockQuantity * p.unitCost), 0)
                from SparePart p
                """, Map.of()));
    }

    private static StockTotals stockTotals(Object[] r) {
        return new StockTotals(toLong(r[0]), toLong(r[1]), toLong(r[2]), toBigDecimal(r[3]));
    }
}
