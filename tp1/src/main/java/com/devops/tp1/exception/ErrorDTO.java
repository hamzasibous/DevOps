package com.devops.tp1.exception;

import java.time.Instant;
import java.util.List;

/** Standard error body returned by every failure. */
public record ErrorDTO(
        String code,
        String message,
        List<FieldViolation> details,
        String path,
        String timestamp
) {
    public ErrorDTO(ErrorCode code, String message, List<FieldViolation> details, String path) {
        this(code.name(), message, details, path, Instant.now().toString());
    }
}
