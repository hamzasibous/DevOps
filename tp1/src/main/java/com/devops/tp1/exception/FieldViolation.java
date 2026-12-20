package com.devops.tp1.exception;

/** One invalid field, exposed in the "details" array of an error response. */
public record FieldViolation(String field, String message) {
}
