package com.devops.tp1.exception;

import java.util.List;

/** Application exception carrying one of the five API error codes. */
public class ApiException extends RuntimeException {

    private final ErrorCode code;
    private final List<FieldViolation> details;

    public ApiException(ErrorCode code, String message) {
        this(code, message, List.of());
    }

    public ApiException(ErrorCode code, String message, List<FieldViolation> details) {
        super(message);
        this.code = code;
        this.details = details == null ? List.of() : details;
    }

    public ErrorCode code() {
        return code;
    }

    public List<FieldViolation> details() {
        return details;
    }

    public static ApiException params(String message) {
        return new ApiException(ErrorCode.PARAMS_NOT_VALID, message);
    }

    public static ApiException body(String message) {
        return new ApiException(ErrorCode.BODY_NOT_VALID, message);
    }

    public static ApiException body(String field, String message) {
        return new ApiException(ErrorCode.BODY_NOT_VALID, message,
                List.of(new FieldViolation(field, message)));
    }

    public static ApiException notFound(String resource, String id) {
        return new ApiException(ErrorCode.RESOURCE_NOT_FOUND,
                resource + " not found for id " + id);
    }
}
