package com.famari.tracking.config;

import com.famari.fleet.enums.vehicle.VehicleFuelType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

/**
 * GPS tracking settings (app.tracking.*). Every value has a default, so nothing has to be configured.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.tracking")
public class TrackingProperties {

    /** A device is "online" when it communicated within this many minutes (PHP: 10). */
    private int onlineWindowMinutes = 10;

    /** Longest time range one GPS history request may cover. */
    private int maxHistoryDays = 7;

    /** Most GPS points one history request returns. */
    private int maxHistoryPoints = 5000;

    /** Most GPS points loaded for one trip route. */
    private int maxRoutePoints = 10000;

    /** Longest date range of a tracking report. */
    private int maxReportDays = 366;

    /** GPS times further than this in the future (device clock drift) are rejected. */
    private int maxFutureSkewMinutes = 10;

    /** How often devices that stopped communicating are flagged offline (milliseconds). */
    private long offlineSweepMs = 60_000;

    /** Currency of the fuel prices below (the PHP report showed US dollars). */
    private String fuelPriceCurrency = "USD";

    /** Price per litre used when a fuel type has no price below (PHP: 1.50). */
    private BigDecimal defaultFuelPrice = new BigDecimal("1.50");

    /** Price per litre (or kWh) by vehicle fuel type, used for fuel cost estimates (PHP getFuelPrice). */
    private Map<VehicleFuelType, BigDecimal> fuelPrices = defaultFuelPrices();

    public BigDecimal fuelPrice(VehicleFuelType fuelType) {
        if (fuelType == null) {
            return defaultFuelPrice;
        }
        return fuelPrices.getOrDefault(fuelType, defaultFuelPrice);
    }

    private static Map<VehicleFuelType, BigDecimal> defaultFuelPrices() {
        Map<VehicleFuelType, BigDecimal> prices = new EnumMap<>(VehicleFuelType.class);
        prices.put(VehicleFuelType.PETROL, new BigDecimal("1.45"));   // PHP "gasoline"
        prices.put(VehicleFuelType.DIESEL, new BigDecimal("1.55"));
        prices.put(VehicleFuelType.ELECTRIC, new BigDecimal("0.15"));
        return prices;
    }
}
