package com.famari.tracking.util;

import com.famari.tracking.dto.fuelsensor.CalibrationPointDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/**
 * Fuel sensor conversions (PHP FuelSensor::voltagesToFuelLevel and fuelLevelToLiters).
 */
public final class FuelLevelUtil {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private FuelLevelUtil() {
    }

    /**
     * Fuel level in percent for a sensor voltage. Without a calibration table the level is linear between
     * the minimum (empty) and maximum (full) voltage, clamped to 0-100. With a table the level is
     * interpolated between the two nearest calibration points (clamped to the first/last point).
     */
    public static BigDecimal voltageToLevel(BigDecimal voltage, BigDecimal minVoltage, BigDecimal maxVoltage,
                                            List<CalibrationPointDto> calibration) {
        double v = voltage.doubleValue();
        if (calibration == null || calibration.isEmpty()) {
            double min = minVoltage.doubleValue();
            double range = maxVoltage.doubleValue() - min;
            if (range <= 0) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            double level = Math.max(0, Math.min(100, (v - min) / range * 100));
            return scale(level);
        }
        List<CalibrationPointDto> points = calibration.stream()
                .sorted(Comparator.comparing(CalibrationPointDto::getVoltage))
                .toList();
        CalibrationPointDto first = points.get(0);
        CalibrationPointDto last = points.get(points.size() - 1);
        if (v <= first.getVoltage().doubleValue()) {
            return scale(first.getFuelLevel().doubleValue());
        }
        if (v >= last.getVoltage().doubleValue()) {
            return scale(last.getFuelLevel().doubleValue());
        }
        for (int i = 1; i < points.size(); i++) {
            CalibrationPointDto point = points.get(i);
            if (v <= point.getVoltage().doubleValue()) {
                CalibrationPointDto prev = points.get(i - 1);
                double voltageRange = point.getVoltage().doubleValue() - prev.getVoltage().doubleValue();
                double fuelRange = point.getFuelLevel().doubleValue() - prev.getFuelLevel().doubleValue();
                if (voltageRange <= 0) {
                    return scale(point.getFuelLevel().doubleValue());
                }
                double offset = v - prev.getVoltage().doubleValue();
                return scale(prev.getFuelLevel().doubleValue() + offset / voltageRange * fuelRange);
            }
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    /** Litres in the tank for a level in percent. */
    public static BigDecimal levelToLiters(BigDecimal levelPercent, BigDecimal tankCapacity) {
        if (levelPercent == null || tankCapacity == null) {
            return null;
        }
        return levelPercent.multiply(tankCapacity).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    /** Level in percent for litres in the tank (null when the capacity is unknown). */
    public static BigDecimal litersToLevel(BigDecimal liters, BigDecimal tankCapacity) {
        if (liters == null || tankCapacity == null || tankCapacity.signum() <= 0) {
            return null;
        }
        return liters.multiply(HUNDRED).divide(tankCapacity, 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal scale(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
