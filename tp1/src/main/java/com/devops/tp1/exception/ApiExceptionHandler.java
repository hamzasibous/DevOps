package com.devops.tp1.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.ArrayList;
import java.util.List;

/**
 * Translates every failure into the documented envelope:
 * { code, message, details, path, timestamp }.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDTO> handleApi(ApiException ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ex.code(), ex.getMessage(), ex.details(), request);
    }

    /** @Valid on a @RequestBody record. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleBodyValidation(
            MethodArgumentNotValidException ex, jakarta.servlet.http.HttpServletRequest request) {
        List<FieldViolation> details = new ArrayList<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.add(new FieldViolation(error.getField(), error.getDefaultMessage()));
        }
        return build(ErrorCode.BODY_NOT_VALID, "Request body is not valid", details, request);
    }

    /** Bean validation on @RequestParam / @PathVariable (Spring 6.1+). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorDTO> handleMethodValidation(
            HandlerMethodValidationException ex, jakarta.servlet.http.HttpServletRequest request) {
        List<FieldViolation> details = new ArrayList<>();
        boolean fromUrl = false;
        for (ParameterValidationResult result : ex.getParameterValidationResults()) {
            MethodParameter parameter = result.getMethodParameter();
            if (parameter.hasParameterAnnotation(RequestParam.class)
                    || parameter.getParameterName() != null
                    && parameter.getParameterName().toLowerCase().contains("id")) {
                fromUrl = true;
            }
            String field = parameter.getParameterName() == null ? "parameter" : parameter.getParameterName();
            for (var error : result.getResolvableErrors()) {
                details.add(new FieldViolation(field, error.getDefaultMessage()));
            }
        }
        ErrorCode code = fromUrl ? ErrorCode.PARAMS_NOT_VALID : ErrorCode.BODY_NOT_VALID;
        return build(code, "Validation failed", details, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDTO> handleConstraintViolation(
            ConstraintViolationException ex, jakarta.servlet.http.HttpServletRequest request) {
        List<FieldViolation> details = ex.getConstraintViolations().stream()
                .map(v -> new FieldViolation(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return build(ErrorCode.PARAMS_NOT_VALID, "URL parameter is not valid", details, request);
    }

    /** Malformed JSON, unknown JSON key, impossible type conversion inside the body. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> handleUnreadableBody(
            HttpMessageNotReadableException ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ErrorCode.BODY_NOT_VALID, "Request body is not valid: " + rootMessage(ex), List.of(), request);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorDTO> handleBadParam(
            Exception ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ErrorCode.PARAMS_NOT_VALID, "URL parameter is not valid: " + ex.getMessage(), List.of(), request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorDTO> handleBadMediaType(
            HttpMediaTypeNotSupportedException ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ErrorCode.BODY_NOT_VALID, "Content-Type must be application/json", List.of(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDTO> handleIntegrity(
            DataIntegrityViolationException ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ErrorCode.BODY_NOT_VALID, "Request violates a data constraint (e.g. duplicate email)",
                List.of(), request);
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorDTO> handleMissingPath(
            Exception ex, jakarta.servlet.http.HttpServletRequest request) {
        return build(ErrorCode.PATH_NOT_FOUND, "Unknown path, see the API documentation", List.of(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDTO> handleBadMethod(
            HttpRequestMethodNotSupportedException ex, jakarta.servlet.http.HttpServletRequest request) {
        ResponseEntity<ErrorDTO> response = build(ErrorCode.PATH_NOT_FOUND,
                "HTTP method " + ex.getMethod() + " is not supported on this path", List.of(), request);
        return new ResponseEntity<>(response.getBody(), HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handleUnexpected(
            Exception ex, jakarta.servlet.http.HttpServletRequest request) {
        log.error("Unexpected server error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(ErrorCode.SERVER_ERROR, "Internal server error, please retry later", List.of(), request);
    }

    private ResponseEntity<ErrorDTO> build(ErrorCode code, String message,
                                           List<FieldViolation> details,
                                           jakarta.servlet.http.HttpServletRequest request) {
        ErrorDTO body = new ErrorDTO(code, message, details, request.getRequestURI());
        return ResponseEntity.status(code.status()).body(body);
    }

    private String rootMessage(Throwable ex) {
        Throwable current = ex;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage() == null ? "unreadable JSON" : current.getMessage();
    }
}
