package com.famari.tracking.dto.gps;

import com.famari.tracking.util.FlexibleDateTimeDeserializer;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GPS message posted by a tracking device or gateway (PHP VehicleTrackingController@receiveGpsData).
 * Field names are camelCase; the PHP snake_case names (device_id, valid_fix, gps_time, fuel_level, ...)
 * are accepted too, so devices configured for the old system keep working. Unknown fields are kept in raw_data.
 */
@Data
@NoArgsConstructor
public class GpsDataRequestDto {

    /** tracking_devices.device_id (IMEI) of the sending device. */
    @NotBlank
    @Size(max = 255)
    @JsonAlias({"device_id", "imei"})
    private String deviceId;

    @NotNull
    @DecimalMin("-90")
    @DecimalMax("90")
    @JsonAlias("lat")
    private BigDecimal latitude;

    @NotNull
    @DecimalMin("-180")
    @DecimalMax("180")
    @JsonAlias({"lng", "lon"})
    private BigDecimal longitude;

    /** km/h; defaults to 0. */
    @PositiveOrZero
    @Max(1000)
    private Integer speed;

    /** Degrees 0-360. */
    @Min(0)
    @Max(360)
    private Integer heading;

    /** Metres. */
    @Min(-1000)
    @Max(100000)
    private Integer altitude;

    @PositiveOrZero
    @Max(255)
    private Integer satellites;

    @PositiveOrZero
    @DecimalMax("999.99")
    private BigDecimal hdop;

    /** Defaults to true. */
    @JsonAlias("valid_fix")
    private Boolean validFix;

    /** Time of the fix; defaults to the time received. ISO, "yyyy-MM-dd HH:mm:ss" or epoch seconds. */
    @JsonAlias("gps_time")
    @JsonDeserialize(using = FlexibleDateTimeDeserializer.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime gpsTime;

    @Size(max = 255)
    private String address;

    @PositiveOrZero
    @DecimalMax("99999999.99")
    private BigDecimal odometer;

    /** Fuel level in percent. */
    @DecimalMin("0")
    @DecimalMax("100")
    @JsonAlias("fuel_level")
    private BigDecimal fuelLevel;

    @PositiveOrZero
    @DecimalMax("999999.99")
    @JsonAlias("fuel_consumed")
    private BigDecimal fuelConsumed;

    @PositiveOrZero
    @JsonAlias("engine_hours")
    private Integer engineHours;

    private Boolean ignition;

    /** Other I/O values of the device (stored as JSON). */
    @JsonAlias("io_data")
    private Map<String, Object> ioData;

    /**
     * Analog input voltages keyed by input number ("1": 3.42). Each active fuel sensor attached to the
     * device whose input number matches gets its level updated from the voltage.
     */
    @JsonAlias("analog_inputs")
    private Map<String, @NotNull @DecimalMin("0") @DecimalMax("99.999") BigDecimal> analogInputs;

    /** Any other fields of the message (kept in raw_data). */
    private final Map<String, Object> extra = new LinkedHashMap<>();

    @JsonAnySetter
    public void putExtra(String name, Object value) {
        extra.put(name, value);
    }

    @JsonAnyGetter
    public Map<String, Object> getExtra() {
        return extra;
    }
}
