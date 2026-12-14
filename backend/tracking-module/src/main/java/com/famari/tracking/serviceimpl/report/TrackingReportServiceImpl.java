package com.famari.tracking.serviceimpl.report;

import com.famari.common.exception.BadRequestException;
import com.famari.fleet.entity.vehicle.Vehicle;
import com.famari.fleet.enums.vehicle.VehicleFuelType;
import com.famari.fleet.repository.vehicle.VehicleRepository;
import com.famari.tracking.config.TrackingProperties;
import com.famari.tracking.constants.TrackingConstants;
import com.famari.tracking.dto.report.DailyActivityDto;
import com.famari.tracking.dto.report.FuelAlertDto;
import com.famari.tracking.dto.report.FuelReportRowDto;
import com.famari.tracking.dto.report.FuelTypeConsumptionDto;
import com.famari.tracking.dto.report.MonthlyCostDto;
import com.famari.tracking.dto.report.TopPerformerDto;
import com.famari.tracking.dto.report.TrackingFuelReportDto;
import com.famari.tracking.dto.report.TrackingSummaryReportDto;
import com.famari.tracking.dto.report.TripReportRow;
import com.famari.tracking.dto.report.VehicleSummaryRowDto;
import com.famari.tracking.dto.vehicletrip.VehicleTripSummaryDto;
import com.famari.tracking.entity.fuelsensor.FuelSensor;
import com.famari.tracking.enums.report.FuelLevelStatus;
import com.famari.tracking.enums.vehicletrip.VehicleTripStatus;
import com.famari.tracking.mapper.device.TrackingDeviceMapper;
import com.famari.tracking.repository.fuelsensor.FuelSensorRepository;
import com.famari.tracking.repository.vehicletrip.VehicleTripRepository;
import com.famari.tracking.service.report.TrackingReportService;
import com.famari.tracking.util.FuelLevelUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingReportServiceImpl implements TrackingReportService {

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH);
    private static final DateTimeFormatter RANGE_END = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
    private static final int DEFAULT_DAYS = 30;

    private final VehicleTripRepository tripRepository;
    private final FuelSensorRepository fuelSensorRepository;
    private final VehicleRepository vehicleRepository;
    private final TrackingProperties properties;

    @Override
    @Transactional(readOnly = true)
    public TrackingSummaryReportDto summary(LocalDate startDate, LocalDate endDate, Long vehicleId) {
        Period period = period(startDate, endDate);
        List<TripReportRow> rows = loadRows(period, vehicleId);
        Map<Long, Vehicle> vehicles = vehicles(rows.stream().map(TripReportRow::vehicleId).toList());
        Map<Long, VehicleTotals> totals = totalsByVehicle(rows);

        List<VehicleSummaryRowDto> summary = totals.entrySet().stream()
                .map(e -> toSummaryRow(vehicles.get(e.getKey()), e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(VehicleSummaryRowDto::getRegistrationNumber, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();

        return TrackingSummaryReportDto.builder()
                .startDate(period.start())
                .endDate(period.end())
                .dateRange(period.label())
                .stats(stats(rows))
                .vehicleSummary(summary)
                .topEfficient(top(summary.stream().filter(s -> s.getAvgEfficiency().signum() > 0).toList(),
                        s -> s.getAvgEfficiency().doubleValue(), VehicleSummaryRowDto::getAvgEfficiency))
                .mostActive(top(summary, s -> s.getTotalTrips(), s -> BigDecimal.valueOf(s.getTotalTrips())))
                .longestDistance(top(summary, s -> s.getTotalDistance().doubleValue(), VehicleSummaryRowDto::getTotalDistance))
                .dailyActivity(dailyActivity(rows, period))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingFuelReportDto fuel(LocalDate startDate, LocalDate endDate, Long vehicleId) {
        Period period = period(startDate, endDate);
        List<TripReportRow> rows = loadRows(period, vehicleId);
        Map<Long, VehicleTotals> totals = totalsByVehicle(rows);

        Specification<FuelSensor> sensorSpec = (root, query, cb) ->
                vehicleId == null ? null : cb.equal(root.get("vehicle").get("id"), vehicleId);
        List<FuelSensor> sensors = fuelSensorRepository.findAll(sensorSpec, Sort.by("id"));

        Map<Long, Vehicle> vehicles = new HashMap<>(vehicles(rows.stream().map(TripReportRow::vehicleId).toList()));
        sensors.forEach(s -> vehicles.putIfAbsent(s.getVehicle().getId(), s.getVehicle()));

        List<FuelReportRowDto> fuelData = sensors.stream()
                .map(s -> toFuelRow(s, totals.getOrDefault(s.getVehicle().getId(), new VehicleTotals())))
                .toList();

        return TrackingFuelReportDto.builder()
                .startDate(period.start())
                .endDate(period.end())
                .dateRange(period.label())
                .currency(properties.getFuelPriceCurrency())
                .stats(stats(rows))
                .fuelData(fuelData)
                .fuelAlerts(alerts(fuelData))
                .dailyFuelConsumption(dailyActivity(rows, period))
                .monthlyCosts(monthlyCosts(rows, vehicles, period))
                .fuelTypeDistribution(fuelTypeDistribution(sensors, totals))
                .build();
    }

    // ----------------------------------------------------------------- loading

    private Period period(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start = startDate != null ? startDate : end.minusDays(DEFAULT_DAYS);
        if (start.isAfter(end)) {
            throw new BadRequestException("The start date must be on or before the end date.");
        }
        if (ChronoUnit.DAYS.between(start, end) > properties.getMaxReportDays()) {
            throw new BadRequestException("A report can cover at most " + properties.getMaxReportDays() + " days.");
        }
        return new Period(start, end);
    }

    /** Trips started from the first day 00:00 to the last day 23:59:59 (inclusive). */
    private List<TripReportRow> loadRows(Period period, Long vehicleId) {
        LocalDateTime from = period.start().atStartOfDay();
        LocalDateTime to = period.end().atTime(LocalTime.MAX);
        return vehicleId == null
                ? tripRepository.findReportRows(from, to)
                : tripRepository.findReportRowsForVehicle(vehicleId, from, to);
    }

    private Map<Long, Vehicle> vehicles(List<Long> ids) {
        Set<Long> unique = new LinkedHashSet<>(ids);
        unique.remove(null);
        Map<Long, Vehicle> map = new HashMap<>();
        if (!unique.isEmpty()) {
            vehicleRepository.findAllById(unique).forEach(v -> map.put(v.getId(), v));
        }
        return map;
    }

    // ----------------------------------------------------------------- calculations

    private static Map<Long, VehicleTotals> totalsByVehicle(List<TripReportRow> rows) {
        Map<Long, VehicleTotals> totals = new LinkedHashMap<>();
        for (TripReportRow row : rows) {
            totals.computeIfAbsent(row.vehicleId(), k -> new VehicleTotals()).add(row);
        }
        return totals;
    }

    private static VehicleTripSummaryDto stats(List<TripReportRow> rows) {
        BigDecimal distance = BigDecimal.ZERO;
        BigDecimal fuel = BigDecimal.ZERO;
        for (TripReportRow row : rows) {
            distance = distance.add(nz(row.distanceKm()));
            fuel = fuel.add(nz(row.fuelConsumed()));
        }
        return VehicleTripSummaryDto.builder()
                .totalTrips(rows.size())
                .totalDistance(scale(distance))
                .totalFuel(scale(fuel))
                .avgEfficiency(ratio(distance, fuel))
                .build();
    }

    private static VehicleSummaryRowDto toSummaryRow(Vehicle vehicle, Long vehicleId, VehicleTotals t) {
        long hours = t.durationMinutes / 60;
        long minutes = t.durationMinutes % 60;
        BigDecimal avgSpeed = t.durationMinutes > 0
                ? t.finishedDistance.multiply(BigDecimal.valueOf(60)).divide(BigDecimal.valueOf(t.durationMinutes), 2, RoundingMode.HALF_UP)
                : scale(BigDecimal.ZERO);
        return VehicleSummaryRowDto.builder()
                .vehicleId(vehicleId)
                .vehicleName(TrackingDeviceMapper.vehicleName(vehicle))
                .registrationNumber(vehicle == null ? null : vehicle.getRegistrationNumber())
                .totalTrips(t.trips)
                .totalDistance(scale(t.distance))
                .totalFuel(scale(t.fuel))
                .avgEfficiency(ratio(t.distance, t.fuel))
                .totalDurationMinutes(t.durationMinutes)
                .totalDuration(hours + "h " + minutes + "m")
                .avgSpeed(avgSpeed)
                .activeTrips(t.active)
                .build();
    }

    private static TopPerformerDto top(List<VehicleSummaryRowDto> rows, ToDoubleFunction<VehicleSummaryRowDto> measure,
                                       Function<VehicleSummaryRowDto, BigDecimal> value) {
        return rows.stream()
                .max(Comparator.comparingDouble(measure))
                .map(r -> TopPerformerDto.builder()
                        .vehicleId(r.getVehicleId())
                        .vehicle(r.getVehicleName())
                        .registrationNumber(r.getRegistrationNumber())
                        .value(value.apply(r))
                        .build())
                .orElse(null);
    }

    /** Distance and fuel per day for every day of the period (PHP generateDailyActivity). */
    private static List<DailyActivityDto> dailyActivity(List<TripReportRow> rows, Period period) {
        Map<LocalDate, BigDecimal[]> days = new LinkedHashMap<>();
        for (LocalDate d = period.start(); !d.isAfter(period.end()); d = d.plusDays(1)) {
            days.put(d, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }
        for (TripReportRow row : rows) {
            BigDecimal[] day = days.get(row.startTime().toLocalDate());
            if (day != null) {
                day[0] = day[0].add(nz(row.distanceKm()));
                day[1] = day[1].add(nz(row.fuelConsumed()));
            }
        }
        List<DailyActivityDto> out = new ArrayList<>(days.size());
        days.forEach((date, v) -> out.add(DailyActivityDto.builder()
                .date(date)
                .label(date.format(DAY_LABEL))
                .distance(scale(v[0]))
                .fuel(scale(v[1]))
                .build()));
        return out;
    }

    private FuelReportRowDto toFuelRow(FuelSensor sensor, VehicleTotals totals) {
        Vehicle vehicle = sensor.getVehicle();
        BigDecimal capacity = sensor.getTankCapacity();
        BigDecimal percent = sensor.getCurrentLevel() != null
                ? sensor.getCurrentLevel()
                : FuelLevelUtil.litersToLevel(sensor.getCurrentLiters(), capacity);
        BigDecimal liters = sensor.getCurrentLiters() != null
                ? sensor.getCurrentLiters()
                : FuelLevelUtil.levelToLiters(sensor.getCurrentLevel(), capacity);
        BigDecimal price = properties.fuelPrice(vehicle.getFuelType());
        return FuelReportRowDto.builder()
                .fuelSensorId(sensor.getId())
                .sensorId(sensor.getSensorId())
                .vehicleId(vehicle.getId())
                .vehicleName(TrackingDeviceMapper.vehicleName(vehicle))
                .registrationNumber(vehicle.getRegistrationNumber())
                .fuelType(vehicle.getFuelType())
                .tankCapacity(capacity)
                .currentLiters(liters)
                .currentPercent(percent)
                .lastReading(sensor.getLastReading())
                .fuelConsumed(scale(totals.fuel))
                .distance(scale(totals.distance))
                .efficiency(ratio(totals.distance, totals.fuel))
                .costEstimate(scale(totals.fuel.multiply(price)))
                .levelStatus(levelStatus(percent))
                .build();
    }

    private static FuelLevelStatus levelStatus(BigDecimal percent) {
        if (percent == null) {
            return FuelLevelStatus.NO_READING;
        }
        double p = percent.doubleValue();
        if (p < TrackingConstants.CRITICAL_FUEL_PERCENT) {
            return FuelLevelStatus.CRITICAL;
        }
        if (p < TrackingConstants.LOW_FUEL_PERCENT) {
            return FuelLevelStatus.LOW;
        }
        if (p > TrackingConstants.FULL_FUEL_PERCENT) {
            return FuelLevelStatus.FULL;
        }
        return FuelLevelStatus.NORMAL;
    }

    /** Sensors below 25 % (critical below 15 %). Sensors that never reported are not alerted. */
    private static List<FuelAlertDto> alerts(List<FuelReportRowDto> rows) {
        return rows.stream()
                .filter(r -> r.getCurrentPercent() != null && r.getCurrentPercent().doubleValue() < TrackingConstants.LOW_FUEL_PERCENT)
                .map(r -> {
                    boolean critical = r.getCurrentPercent().doubleValue() < TrackingConstants.CRITICAL_FUEL_PERCENT;
                    String pct = r.getCurrentPercent().setScale(1, RoundingMode.HALF_UP).toPlainString();
                    return FuelAlertDto.builder()
                            .vehicleId(r.getVehicleId())
                            .vehicle(r.getVehicleName())
                            .registrationNumber(r.getRegistrationNumber())
                            .message((critical ? "Critical fuel level: " : "Low fuel level: ") + pct + "%")
                            .type(critical ? "danger" : "warning")
                            .levelPercent(r.getCurrentPercent())
                            .build();
                })
                .toList();
    }

    /** Fuel and estimated cost per calendar month of the period, priced by each vehicle's fuel type. */
    private List<MonthlyCostDto> monthlyCosts(List<TripReportRow> rows, Map<Long, Vehicle> vehicles, Period period) {
        Map<YearMonth, BigDecimal[]> months = new LinkedHashMap<>();
        for (YearMonth m = YearMonth.from(period.start()); !m.isAfter(YearMonth.from(period.end())); m = m.plusMonths(1)) {
            months.put(m, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }
        for (TripReportRow row : rows) {
            BigDecimal[] month = months.get(YearMonth.from(row.startTime()));
            if (month == null || row.fuelConsumed() == null) {
                continue;
            }
            Vehicle vehicle = vehicles.get(row.vehicleId());
            BigDecimal price = properties.fuelPrice(vehicle == null ? null : vehicle.getFuelType());
            month[0] = month[0].add(row.fuelConsumed());
            month[1] = month[1].add(row.fuelConsumed().multiply(price));
        }
        List<MonthlyCostDto> out = new ArrayList<>(months.size());
        months.forEach((m, v) -> out.add(MonthlyCostDto.builder()
                .yearMonth(m.toString())
                .month(m.format(MONTH_LABEL))
                .fuel(scale(v[0]))
                .cost(scale(v[1]))
                .build()));
        return out;
    }

    /** Fuel consumed per fuel type over the vehicles that have a fuel sensor (each vehicle counted once). */
    private static List<FuelTypeConsumptionDto> fuelTypeDistribution(List<FuelSensor> sensors, Map<Long, VehicleTotals> totals) {
        Map<VehicleFuelType, BigDecimal> byType = new EnumMap<>(VehicleFuelType.class);
        sensors.stream()
                .map(FuelSensor::getVehicle)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Vehicle::getId, v -> v, (a, b) -> a, LinkedHashMap::new))
                .values()
                .forEach(v -> {
                    if (v.getFuelType() == null) {
                        return;
                    }
                    VehicleTotals t = totals.get(v.getId());
                    byType.merge(v.getFuelType(), t == null ? BigDecimal.ZERO : t.fuel, BigDecimal::add);
                });
        return byType.entrySet().stream()
                .map(e -> FuelTypeConsumptionDto.builder().fuelType(e.getKey()).consumption(scale(e.getValue())).build())
                .toList();
    }

    // ----------------------------------------------------------------- helpers

    private static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static BigDecimal scale(BigDecimal value) {
        return nz(value).setScale(2, RoundingMode.HALF_UP);
    }

    /** a / b with 2 decimals, 0 when b is 0. */
    private static BigDecimal ratio(BigDecimal a, BigDecimal b) {
        if (b == null || b.signum() <= 0) {
            return scale(BigDecimal.ZERO);
        }
        return nz(a).divide(b, 2, RoundingMode.HALF_UP);
    }

    /** Report period with its display label ("Nov 08 - Dec 08, 2026"). */
    private record Period(LocalDate start, LocalDate end) {
        String label() {
            return start.format(DAY_LABEL) + " - " + end.format(RANGE_END);
        }
    }

    /** Running totals of one vehicle's trips. */
    private static final class VehicleTotals {
        private long trips;
        private long active;
        private BigDecimal distance = BigDecimal.ZERO;
        private BigDecimal fuel = BigDecimal.ZERO;
        /** Distance of the trips that have an end time (for the average speed). */
        private BigDecimal finishedDistance = BigDecimal.ZERO;
        private long durationMinutes;

        void add(TripReportRow row) {
            trips++;
            distance = distance.add(nz(row.distanceKm()));
            fuel = fuel.add(nz(row.fuelConsumed()));
            if (row.status() == VehicleTripStatus.ONGOING) {
                active++;
            }
            if (row.endTime() != null && row.startTime() != null && row.endTime().isAfter(row.startTime())) {
                durationMinutes += Duration.between(row.startTime(), row.endTime()).toMinutes();
                finishedDistance = finishedDistance.add(nz(row.distanceKm()));
            }
        }
    }
}
