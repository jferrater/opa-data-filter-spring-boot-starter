package com.github.jferrater.opa.datafilter.query.service;

import com.github.jferrater.opa.datafilter.query.service.model.ApiError;
import com.github.jferrater.opa.datafilter.query.service.model.QueryResponse;
import opa.datafilter.core.ast.db.query.exception.OpaClientException;
import opa.datafilter.core.ast.db.query.exception.PartialEvauationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for OPA Query Service.
 *
 * @author joffryferrater
 */
@ControllerAdvice
public class CustomExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomExceptionHandler.class);

    @ExceptionHandler(OpaClientException.class)
    public ResponseEntity<QueryResponse> handleOpaClientException(OpaClientException e) {
        LOGGER.error("OPA Client error: {}", e.getMessage(), e);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    @ExceptionHandler(PartialEvauationException.class)
    public ResponseEntity<QueryResponse> handlePartialEvaluationException(PartialEvauationException e) {
        LOGGER.warn("Partial evaluation restriction: {}", e.getMessage());
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<QueryResponse> handleValidationException(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        LOGGER.warn("Validation error on request body: {}", errorMsg);
        return errorResponse(HttpStatus.BAD_REQUEST, "Validation failed: " + errorMsg);
    }

    @ExceptionHandler(ConversionFailedException.class)
    public ResponseEntity<QueryResponse> handleConversionFailedException(ConversionFailedException e) {
        LOGGER.warn("Conversion error: {}", e.getMessage());
        return errorResponse(HttpStatus.BAD_REQUEST, "Invalid request param: " + e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<QueryResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        LOGGER.warn("Illegal argument: {}", e.getMessage());
        return errorResponse(HttpStatus.BAD_REQUEST, "Invalid request param: " + e.getMessage());
    }

    public ResponseEntity<QueryResponse> handleIllegalArgumentExceptionException(IllegalArgumentException e) {
        return handleIllegalArgumentException(e);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<QueryResponse> handleException(Exception e) {
        LOGGER.error("Unhandled exception: {}", e.getMessage(), e);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    private ResponseEntity<QueryResponse> errorResponse(HttpStatus status, String message) {
        ApiError apiError = new ApiError(status.value(), message);
        QueryResponse queryResponse = new QueryResponse();
        queryResponse.setErrors(List.of(apiError));
        return new ResponseEntity<>(queryResponse, status);
    }
}
