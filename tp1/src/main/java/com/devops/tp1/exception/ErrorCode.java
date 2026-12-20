package com.devops.tp1.exception;

import org.springframework.http.HttpStatus;

/** The five error codes required by the assignment and their HTTP status. */
public enum ErrorCode {
    PARAMS_NOT_VALID(HttpStatus.BAD_REQUEST),
    BODY_NOT_VALID(HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND),
    PATH_NOT_FOUND(HttpStatus.NOT_FOUND),
    SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
