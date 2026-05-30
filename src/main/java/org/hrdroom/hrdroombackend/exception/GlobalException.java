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
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;

import java.util.*;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class GlobalException {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request) {

        log.error(ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
                        .message("File size is too large. Maximum allowed size is 50MB")
                        .payload(null)
                        .status(HttpStatus.BAD_REQUEST.value())
                        .code("MAX_UPLOAD_SIZE_EXCEEDED")
                        .isSuccess(false)
                        .timestamp(Instant.now())
                        .path(request.getRequestURI())
                        .build());
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ApiResponse<Void>> handleJsonProcessingException(
            JsonProcessingException e,
            HttpServletRequest request
    ) {
        log.error(e.getMessage(), e);

        List<ErrorDetails> errorDetails = new ArrayList<>();
        
        String fieldName = "field";
        String message = "Invalid input format";
        String reason = "JSON_PARSE_ERROR";

        if (e instanceof com.fasterxml.jackson.databind.JsonMappingException jme) {
            if (jme.getPath() != null && !jme.getPath().isEmpty()) {
                fieldName = jme.getPath().get(jme.getPath().size() - 1).getFieldName();
            }
        }

        if (e instanceof InvalidFormatException ife) {
            Class<?> targetType = ife.getTargetType();
            reason = "INVALID_TYPE";
            
            if (targetType.equals(Integer.class) || targetType.equals(Long.class)) {
                message = fieldName + " must be a number";
            } else if (targetType.equals(UUID.class)) {
                message = fieldName + " must be a valid UUID format";
            } else if (targetType.equals(Boolean.class)) {
                message = fieldName + " must be true or false";
            } else if (targetType.isEnum()) {
                List<String> allowedValues = Arrays.stream(targetType.getEnumConstants())
                        .map(Object::toString)
                        .toList();
                message = fieldName + " must be one of: " + String.join(", ", allowedValues);
                reason = "INVALID_ENUM_VALUE";
            } else {
                message = fieldName + " must be of type " + targetType.getSimpleName();
            }
        } else if (e instanceof MismatchedInputException mie) {
            String originalMessage = mie.getOriginalMessage();
            if (originalMessage != null && originalMessage.toLowerCase().contains("missing")) {
                message = fieldName + " is required";
                reason = "REQUIRED_FIELD";
            } else {
                message = fieldName + " has invalid input";
                reason = "INVALID_INPUT";
            }
        } else {
            message = e.getOriginalMessage();
        }

        errorDetails.add(ErrorDetails.builder()
                .field(fieldName)
                .reason(reason)
                .message(message)
                .build());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>builder()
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
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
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
        Throwable rootCause = ex.getMostSpecificCause();

        if (rootCause instanceof InvalidFormatException invalidFormatException) {
            String fieldName = "field";
            if (invalidFormatException.getPath() != null && !invalidFormatException.getPath().isEmpty()) {
                fieldName = invalidFormatException.getPath().get(invalidFormatException.getPath().size() - 1).getFieldName();
            }

            Class<?> targetType = invalidFormatException.getTargetType();
            String message = String.format("%s must be of type %s", fieldName, targetType.getSimpleName());

            if (targetType.isEnum()) {
                List<String> allowedValues = Arrays.stream(targetType.getEnumConstants())
                        .map(Object::toString)
                        .toList();
                message = fieldName + " must be one of: " + String.join(", ", allowedValues);

                errorDetails.add(ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_ENUM_VALUE")
                        .message(message)
                        .allowedValues(allowedValues)
                        .build());
            } else if (targetType.equals(UUID.class)) {
                errorDetails.add(ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_UUID_FORMAT")
                        .message(fieldName + " must be a valid UUID format")
                        .build());
            } else {
                errorDetails.add(ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_TYPE")
                        .message(message)
                        .build());
            }
        } else if (rootCause instanceof MismatchedInputException mismatchedInputException) {
            String fieldName = "field";
            if (mismatchedInputException.getPath() != null && !mismatchedInputException.getPath().isEmpty()) {
                fieldName = mismatchedInputException.getPath().get(mismatchedInputException.getPath().size() - 1).getFieldName();
            }

            String message = mismatchedInputException.getOriginalMessage();
            if (message != null && message.toLowerCase().contains("missing")) {
                errorDetails.add(ErrorDetails.builder()
                        .field(fieldName)
                        .reason("REQUIRED_FIELD")
                        .message(fieldName + " is required")
                        .build());
            } else {
                errorDetails.add(ErrorDetails.builder()
                        .field(fieldName)
                        .reason("INVALID_INPUT")
                        .message(fieldName + " has invalid input")
                        .build());
            }
        } else if (rootCause instanceof JsonParseException) {
            errorDetails.add(ErrorDetails.builder()
                    .field(null)
                    .reason("MALFORMED_JSON")
                    .message("Request body contains malformed JSON")
                    .build());
        } else {
            String message = "Request body is malformed or unreadable";
            String reason = "INVALID_REQUEST";
            String field = null;

            if (rootCause != null && rootCause != ex) {
                message = rootCause.getMessage();

                if (message != null && message.contains("not one of the values accepted for Enum class")) {
                    reason = "INVALID_ENUM_VALUE";

                    String typeName = "value";

                    if (message.contains("type `")) {
                        int typeStart = message.indexOf("type `") + 6;
                        int typeEnd = message.indexOf("`", typeStart);
                        if (typeStart != -1 && typeEnd != -1) {
                            typeName = message.substring(typeStart, typeEnd);

                            if (typeName.contains(".")) {
                                typeName = typeName.substring(typeName.lastIndexOf(".") + 1);
                            }

                            typeName = Character.toLowerCase(typeName.charAt(0)) + typeName.substring(1);
                        }
                    }

                    int start = message.indexOf("[");
                    int end = message.lastIndexOf("]");
                    if (start != -1 && end != -1) {
                        String allowed = message.substring(start, end + 1);
                        message = typeName + " must be one of: " + allowed;
                    }
                } else if (message != null && message.contains("java.util.UUID")) {
                    reason = "INVALID_UUID_FORMAT";
                    message = "Invalid UUID format";

                    if (rootCause instanceof com.fasterxml.jackson.databind.JsonMappingException jme) {
                        if (jme.getPath() != null && !jme.getPath().isEmpty()) {
                            field = jme.getPath().get(jme.getPath().size() - 1).getFieldName();
                            message = field + " must be a valid UUID format";
                        }
                    }
                }

                if (message != null && message.contains("at [Source")) {
                    message = message.substring(0, message.indexOf("at [Source")).trim();
                }
            }

            errorDetails.add(ErrorDetails.builder()
                    .field(field)
                    .reason(reason)
                    .message(message)
                    .build());
        }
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