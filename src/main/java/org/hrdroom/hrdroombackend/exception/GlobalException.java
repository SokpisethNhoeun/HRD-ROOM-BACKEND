package org.hrdroom.hrdroombackend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalException {

    @ExceptionHandler(UnAuthorizedAccessException.class)
    public ApiResponse<ErrorDetails> handleUnAuthorizedAccessException(
            UnAuthorizedAccessException e,
            HttpServletRequest request
    ) {
        return ApiResponse.error(e.getMessage(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ApiResponse<ErrorDetails> handleResourceNotFoundException(
            ResourceNotFoundException e,
            HttpServletRequest request
    ) {
        return ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BadRequestException.class)
    public ApiResponse<ErrorDetails> handleBadRequestException(
            BadRequestException e,
            HttpServletRequest request
    ) {
        return ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(ConflictException.class)
    public ApiResponse<ErrorDetails> handleConflictException(
            ConflictException e,
            HttpServletRequest request
    ) {
        return ApiResponse.error(e.getMessage(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ApiResponse<ErrorDetails> handleHttpClientErrorException(
            HttpClientErrorException e,
            HttpServletRequest request
    ) {
        if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            return ApiResponse.error("Invalid credentials", HttpStatus.UNAUTHORIZED, request);
        }

        log.error("HttpClientErrorException: {}", e.getMessage());

        return ApiResponse.error("Something went wrong", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<ErrorDetails> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new HashMap<>();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            validationErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return ApiResponse.validationError(
                "Validation failed",
                validationErrors,
                HttpStatus.BAD_REQUEST,
                request
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ApiResponse<ErrorDetails> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e,
            HttpServletRequest request
    ) {
        return ApiResponse.error(
                e.getParameterName() + " is required",
                HttpStatus.BAD_REQUEST,
                request
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiResponse<ErrorDetails> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e,
            HttpServletRequest request
    ) {
        String message = e.getName() + " has invalid value";

        if ("action".equals(e.getName())) {
            message = "action must be REGISTRATION or FORGOT_PASSWORD";
        }

        return ApiResponse.error(
                message,
                HttpStatus.BAD_REQUEST,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleConstraintViolationException(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new HashMap<>();

        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();

            if (fieldName.contains(".")) {
                fieldName = fieldName.substring(fieldName.lastIndexOf(".") + 1);
            }

            validationErrors.put(fieldName, violation.getMessage());
        });

        ErrorDetails errorDetails = ErrorDetails.builder()
                .message("Validation failed")
                .instance(request.getRequestURI())
                .status(HttpStatus.BAD_REQUEST.value())
                .timestamp(Instant.now())
                .details(validationErrors)
                .build();

        ApiResponse<ErrorDetails> response = ApiResponse.<ErrorDetails>builder()
                .message("Validation failed")
                .payload(null)
                .status(HttpStatus.BAD_REQUEST)
                .isSuccess(false)
                .timestamp(Instant.now())
                .error(errorDetails)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}