package com.famari.fuel.constants;

import java.util.Set;

/**
 * Fuel module constants.
 */
public final class FuelConstants {

    private FuelConstants() {
    }

    /** fuel_records.fuel_type values (stored lower-case, as in the PHP data). */
    public static final String FUEL_TYPE_PATTERN = "(?i)petrol|diesel";

    public static final Set<String> FUEL_RECORD_SORT_FIELDS = Set.of(
            "id", "fuelDate", "createdAt", "liters", "pricePerLiter", "totalCost", "odometerReading",
            "fuelStation", "fuelType");

    public static final Set<String> FUEL_STATION_SORT_FIELDS = Set.of(
            "id", "name", "brand", "city", "state", "createdAt", "currentDieselPrice", "currentPetrolPrice");

    /** Scale of fuel_stations.latitude / longitude (decimal(10,8) / decimal(11,8)). */
    public static final int COORDINATE_SCALE = 8;
}
