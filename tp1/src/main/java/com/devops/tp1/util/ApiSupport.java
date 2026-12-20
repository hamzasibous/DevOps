package com.devops.tp1.util;

import com.devops.tp1.exception.ApiException;
import com.devops.tp1.model.Location;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

/** Small validation / formatting helpers shared by the services. */
public final class ApiSupport {

    private ApiSupport() {
    }

    /** Checks page/limit and builds a stable "newest first" page request. */
    public static Pageable pageable(int page, int limit, int maxLimit, String sortField) {
        if (page < 0) {
            throw ApiException.params("page must be >= 0");
        }
        if (limit < 1 || limit > maxLimit) {
            throw ApiException.params("limit must be between 1 and " + maxLimit);
        }
        return PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, sortField, "id"));
    }

    /** Converts a string id coming from a JSON body into the internal numeric id. */
    public static long parseBodyId(String value, String field) {
        if (value == null || !value.matches("\\d+")) {
            throw ApiException.body(field, field + " must be a numeric id");
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw ApiException.body(field, field + " must be a numeric id");
        }
    }

    /** ISO date (yyyy-MM-dd) between 1900-01-01 and today. */
    public static void validateDateOfBirth(String value) {
        if (value == null) {
            return;
        }
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.isBefore(LocalDate.of(1900, 1, 1)) || date.isAfter(LocalDate.now())) {
                throw ApiException.body("dateOfBirth", "dateOfBirth must be between 1900-01-01 and today");
            }
        } catch (DateTimeParseException ex) {
            throw ApiException.body("dateOfBirth", "dateOfBirth must be an ISO date (yyyy-MM-dd)");
        }
    }

    /** Accepts the documented syntax (+7:00, -1:00) and rejects impossible offsets. */
    public static void validateTimezone(Location location) {
        if (location == null || location.getTimezone() == null) {
            return;
        }
        String tz = location.getTimezone();
        if (!tz.matches("^[+-]\\d{1,2}:\\d{2}$")) {
            throw ApiException.body("location.timezone", "timezone must look like +7:00 or -1:00");
        }
        String sign = tz.substring(0, 1);
        String[] parts = tz.substring(1).split(":");
        String normalized = sign + String.format("%02d", Integer.parseInt(parts[0])) + ":" + parts[1];
        try {
            ZoneOffset.of(normalized);
        } catch (DateTimeException ex) {
            throw ApiException.body("location.timezone", "timezone offset is not valid");
        }
    }

    /** 0..1 for accuracy/f1/auc, >= 0 for rmse/mae. */
    public static void validateMetricValue(String metric, Double value) {
        if (value == null || !Double.isFinite(value)) {
            throw ApiException.body("value", "value must be a finite number");
        }
        if ("accuracy".equals(metric) || "f1".equals(metric) || "auc".equals(metric)) {
            if (value < 0 || value > 1) {
                throw ApiException.body("value", "value must be between 0 and 1 for " + metric);
            }
        } else if (value < 0) {
            throw ApiException.body("value", "value must be positive or zero for " + metric);
        }
    }

    public static String iso(Instant instant) {
        return instant == null ? null : instant.toString();
    }

    /** 50-character maximum preview used in list responses. */
    public static String preview(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 50 ? value : value.substring(0, 50);
    }
}
