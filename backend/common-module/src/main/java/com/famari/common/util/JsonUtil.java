package com.famari.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.famari.common.exception.BadRequestException;

/**
 * Converts objects to/from JSON text. JSON columns of the old MySQL schema
 * (e.g. fuel_stations.services, tracking_devices.configuration) are stored as TEXT
 * and read/written with these helpers.
 */
public final class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtil() {
    }

    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Could not convert value to JSON: " + ex.getOriginalMessage());
        }
    }

    public static <T> T fromJson(String json, Class<T> type) {
        if (StringUtil.isBlank(json)) {
            return null;
        }
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Invalid JSON: " + ex.getOriginalMessage());
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> type) {
        if (StringUtil.isBlank(json)) {
            return null;
        }
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException ex) {
            throw new BadRequestException("Invalid JSON: " + ex.getOriginalMessage());
        }
    }
}
