package com.famari.tracking.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Reads the GPS time sent by devices and gateways in any common form:
 * ISO "2026-12-08T10:15:30", "2026-12-08 10:15:30", with an offset or Z ("2026-12-08T07:15:30Z"),
 * or Unix epoch seconds / milliseconds (number or numeric text). Times with an offset are converted
 * to the server time zone.
 */
public class FlexibleDateTimeDeserializer extends StdDeserializer<LocalDateTime> {

    private static final DateTimeFormatter SPACE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm[:ss][.SSS]");
    /** Values below this are epoch seconds, above are epoch milliseconds. */
    private static final long MILLIS_THRESHOLD = 100_000_000_000L;

    public FlexibleDateTimeDeserializer() {
        super(LocalDateTime.class);
    }

    @Override
    public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        JsonToken token = parser.currentToken();
        if (token == JsonToken.VALUE_NUMBER_INT || token == JsonToken.VALUE_NUMBER_FLOAT) {
            return fromEpoch(parser.getValueAsLong());
        }
        String text = parser.getValueAsString();
        if (text == null || text.isBlank()) {
            return null;
        }
        String value = text.trim();
        if (value.chars().allMatch(Character::isDigit)) {
            return fromEpoch(Long.parseLong(value));
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ignored) {
            // try the next format
        }
        try {
            return LocalDateTime.parse(value, SPACE_FORMAT);
        } catch (DateTimeParseException ignored) {
            // try the next format
        }
        try {
            return OffsetDateTime.parse(value.replace(' ', 'T'))
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (DateTimeParseException ex) {
            return (LocalDateTime) context.handleWeirdStringValue(LocalDateTime.class, value,
                    "Use ISO date-time (2026-12-08T10:15:30), 'yyyy-MM-dd HH:mm:ss' or epoch seconds");
        }
    }

    private static LocalDateTime fromEpoch(long value) {
        Instant instant = value < MILLIS_THRESHOLD ? Instant.ofEpochSecond(value) : Instant.ofEpochMilli(value);
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
