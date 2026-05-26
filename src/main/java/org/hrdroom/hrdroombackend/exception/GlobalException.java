package org.hrdroom.hrdroombackend.exception;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.enumeration.response.AuthErrorCode;
import org.hrdroom.hrdroombackend.model.enumeration.response.CommonErrorCode;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.*;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalException {

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ApiResponse<Void>> handleJsonProcessingException(
            JsonProcessingException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Malformed JSON in request: " + e.getOriginalMessage(), HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ApiResponse<Void>> handleTooManyRequestsException(
            TooManyRequestsException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", String.valueOf(e.getRetryAfterSeconds()))
                .body(ApiResponse.<Void>builder()
                        .message(e.getMessage())
                        .payload(null)
                        .status(HttpStatus.TOO_MANY_REQUESTS.value())
                        .code(HttpStatus.TOO_MANY_REQUESTS.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(null)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(ForbiddenAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbiddenException(
            ForbiddenAccessException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .message(e.getMessage())
                        .payload(null)
                        .status(HttpStatus.FORBIDDEN.value())
                        .code(AuthErrorCode.ACCESS_DENIED.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(null)
                        .path(request.getRequestURI())
                        .build());
    }


    @ExceptionHandler(UnAuthorizedAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnAuthorizedAccessException(
            UnAuthorizedAccessException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .message(e.getMessage())
                        .payload(null)
                        .status(HttpStatus.UNAUTHORIZED.value())
                        .code(AuthErrorCode.UNAUTHORIZED.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(null)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(UnsupportedMediaUploadException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnsupportedMediaUploadException(
            UnsupportedMediaUploadException e,
            HttpServletRequest request
    ) {

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiResponse.<Void>builder()
                        .message(e.getMessage())
                        .payload(null)
                        .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value())
                        .code(HttpStatus.UNSUPPORTED_MEDIA_TYPE.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(List.of(e.getErrorDetails()))
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND, request));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequestException(
            BadRequestException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflictException(
            ConflictException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(e.getMessage(), HttpStatus.CONFLICT, request));
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpClientErrorException(
            HttpClientErrorException e,
            HttpServletRequest request
    ) {
        if (e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.BAD_REQUEST) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.<Void>builder()
                            .message("Invalid email or password")
                            .payload(null)
                            .status(HttpStatus.UNAUTHORIZED.value())
                            .code(AuthErrorCode.UNAUTHORIZED.name())
                            .isSuccess(false)
                            .timestamp(Instant.now())
                            .errors(null)
                            .path(request.getRequestURI())
                            .build());
        }

        log.error("HttpClientErrorException: {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Something went wrong", HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, ErrorDetails> errorMap = new LinkedHashMap<>();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String fieldName = fieldError.getField();
            if (!errorMap.containsKey(fieldName)) {
                errorMap.put(fieldName, ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_" + fieldName.toUpperCase() + "_FORMAT")
                        .message(fieldError.getDefaultMessage())
                        .allowedValues(null)
                        .build());
            }
        }

        List<ErrorDetails> errors = new ArrayList<>(errorMap.values());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .message("Validation failed")
                        .payload(null)
                        .status(HttpStatus.BAD_REQUEST.value())
                        .code(CommonErrorCode.VALIDATION_ERROR.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(errors)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleManualValidationException(
            ValidationException ex,
            HttpServletRequest request
    ) {

        Map<String, ErrorDetails> errorMap = new LinkedHashMap<>();

        for (ErrorDetails errorDetail : ex.getFieldErrors()) {
            String fieldName = errorDetail.getField();
            if (!errorMap.containsKey(fieldName)) {
                errorMap.put(fieldName, errorDetail);
            }
        }

        List<ErrorDetails> errors = new ArrayList<>(errorMap.values());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .message("Validation failed")
                        .payload(null)
                        .status(HttpStatus.BAD_REQUEST.value())
                        .code(CommonErrorCode.VALIDATION_ERROR.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(errors)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        e.getParameterName() + " is required",
                        HttpStatus.BAD_REQUEST,
                        request
                ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e,
            HttpServletRequest request
    ) {
        String message = e.getName() + " has invalid value";

        if ("action".equals(e.getName())) {
            message = "action must be REGISTRATION or FORGOT_PASSWORD";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        message,
                        HttpStatus.BAD_REQUEST,
                        request
                ));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolationException(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {

        Map<String, ErrorDetails> errorMap = new LinkedHashMap<>();

        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();

            if (fieldName.contains(".")) {
                fieldName = fieldName.substring(fieldName.lastIndexOf(".") + 1);
            }

            if (!errorMap.containsKey(fieldName)) {
                ErrorDetails err = ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_" + fieldName.toUpperCase() + "_FORMAT")
                        .message(violation.getMessage())
                        .allowedValues(null)
                        .build();
                errorMap.put(fieldName, err);
            }
        });

        List<ErrorDetails> errorDetails = new ArrayList<>(errorMap.values());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.builder()
                        .message("Validation failed")
                        .payload(null)
                        .status(HttpStatus.BAD_REQUEST.value())
                        .code(CommonErrorCode.VALIDATION_ERROR.name())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(errorDetails)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        List<ErrorDetails> errorDetails = new ArrayList<>();

        Throwable cause = ex;

        while (cause != null) {

            log.error("cause: {}", cause.getClass().getName());

            errorDetails.add(ErrorDetails.builder()
                    .field("")
                    .reason("INVALID_Validation")
                    .message(cause.getMessage())
                    .allowedValues(null)
                    .build());

            if (cause instanceof InvalidFormatException invalidFormatException) {
                Class<?> targetType = invalidFormatException.getTargetType();

                if (targetType != null && targetType.isEnum()) {
                    String fieldName = "field";

                    if (!invalidFormatException.getPath().isEmpty()
                            && invalidFormatException.getPath().getFirst().getPropertyName() != null) {
                        fieldName = invalidFormatException.getPath().getFirst().getPropertyName();
                    }

                    List<String> allowedValues = Arrays.stream(targetType.getEnumConstants())
                            .map(Object::toString)
                            .toList();

                    errorDetails.add(ErrorDetails.builder()
                            .field(fieldName)
                            .reason("INVALID_ENUM_VALUE")
                            .message(fieldName + " must be one of: " + String.join(", ", allowedValues))
                            .allowedValues(allowedValues)
                            .build());
                }
            }

            if (cause instanceof MismatchedInputException mismatchedInputException) {
                String fieldName = "field";

                if (mismatchedInputException.getPath() != null
                        && !mismatchedInputException.getPath().isEmpty()
                        && mismatchedInputException.getPath().getFirst().getPropertyName() != null) {
                    fieldName = mismatchedInputException.getPath().getFirst().getPropertyName();
                }

                String message = mismatchedInputException.getOriginalMessage();

                if (message != null && message.toLowerCase().contains("missing")) {
                    errorDetails.add(ErrorDetails.builder()
                            .field(fieldName)
                            .reason("REQUIRED_FIELD")
                            .message(fieldName + " is required")
                            .build());
                }
            }

            if (cause instanceof JsonParseException) {
                errorDetails.add(ErrorDetails.builder()
                        .field(null)
                        .reason("MALFORMED_JSON")
                        .message("Request body contains malformed JSON")
                        .build());
            }

            cause = cause.getCause();
        }

        if (!errorDetails.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<Void>builder()
                            .message("Validation failed")
                            .code(CommonErrorCode.VALIDATION_ERROR.name())
                            .payload(null)
                            .status(HttpStatus.BAD_REQUEST.value())
                            .isSuccess(false)
                            .timestamp(Instant.now())
                            .errors(errorDetails)
                            .path(request.getRequestURI())
                            .build());
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .message("Request body is malformed or unreadable.")
                        .code(CommonErrorCode.INVALID_REQUEST_BODY.name())
                        .payload(null)
                        .status(HttpStatus.BAD_REQUEST.value())
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .errors(errorDetails)
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ApiResponse<Void>> handleFeignNotFound(
            FeignException.NotFound e,
            HttpServletRequest request
    ) {
        log.warn("External resource not found via Feign: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Requested external resource was not found", HttpStatus.NOT_FOUND, request));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiResponse<Void>> handleFeignException(
            FeignException e,
            HttpServletRequest request
    ) {
        log.error("Feign call failed with status {}: {}", e.status(), e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ApiResponse.error("External service is temporarily unavailable", HttpStatus.BAD_GATEWAY, request));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateKey(
            DuplicateKeyException e,
            HttpServletRequest request
    ) {
        log.warn("Duplicate key: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error("Resource already exists", HttpStatus.CONFLICT, request));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException e,
            HttpServletRequest request
    ) {
        String detail = e.getMostSpecificCause() != null ? e.getMostSpecificCause().getMessage() : e.getMessage();
        log.warn("Data integrity violation: {}", detail);

        String message;
        HttpStatus status;
        String lower = detail == null ? "" : detail.toLowerCase();
        if (lower.contains("foreign key")) {
            message = "Referenced resource does not exist";
            status = HttpStatus.BAD_REQUEST;
        } else if (lower.contains("unique") || lower.contains("duplicate")) {
            message = "Resource already exists";
            status = HttpStatus.CONFLICT;
        } else if (lower.contains("not null") || lower.contains("null value")) {
            message = "Required field is missing";
            status = HttpStatus.BAD_REQUEST;
        } else if (lower.contains("check constraint")) {
            message = "Invalid value provided";
            status = HttpStatus.BAD_REQUEST;
        } else {
            message = "Request violates data integrity constraints";
            status = HttpStatus.BAD_REQUEST;
        }
        return ResponseEntity.status(status).body(ApiResponse.error(message, status, request));
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataAccess(
            DataAccessException e,
            HttpServletRequest request
    ) {
        log.error("Database access error", e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Could not process the request", HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Access denied", HttpStatus.FORBIDDEN, request));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoHandlerFound(
            NoHandlerFoundException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Endpoint not found", HttpStatus.NOT_FOUND, request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(
            IllegalArgumentException e,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        e.getMessage() != null ? e.getMessage() : "Invalid argument",
                        HttpStatus.BAD_REQUEST,
                        request));
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ApiResponse<Void>> handleNullPointer(
            NullPointerException e,
            HttpServletRequest request
    ) {
        log.error("Null pointer exception", e);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Request could not be processed", HttpStatus.BAD_REQUEST, request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUncaughtException(
            Exception e,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR, request));
    }

    private ResponseEntity<ApiResponse<Object>> buildValidationErrorResponse(
            List<ErrorDetails> validationErrors,
            HttpServletRequest request
    ) {

        ApiResponse<Object> response = ApiResponse.builder()
                .message("Validation failed")
                .payload(null)
                .status(HttpStatus.BAD_REQUEST.value())
                .isSuccess(false)
                .timestamp(Instant.now())
                .errors(validationErrors)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}