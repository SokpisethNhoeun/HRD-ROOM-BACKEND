package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(value = {"success","message", "payload", "status", "path", "timestamp", "code","errors"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String message;
    private T payload;
    private Integer status;
    private String code;

    @JsonProperty("success")
    private Boolean isSuccess;
    private Instant timestamp;
    private List<ErrorDetails> errors;
    private String path;

    private static String getCurrentRequestUri() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest().getRequestURI();
        }
        return null;
    }

    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.any(message, null);
    }

    public static <T> ApiResponse<T> success(String message, T payload) {
        return ApiResponse.any(message, payload, HttpStatus.OK, true, Instant.now(), null, getCurrentRequestUri());
    }

    public static <T> ApiResponse<T> success(String message, T payload, HttpStatus status) {
        return ApiResponse.any(message, payload, status, true, Instant.now(), null, getCurrentRequestUri());
    }

    public static ApiResponse error(String message, HttpStatus status, HttpServletRequest request) {
        return ApiResponse.builder()
                .message(message)
                .payload(null)
                .status(status.value())
                .isSuccess(false)
                .timestamp(Instant.now())
                .errors(null)
                .path(request.getRequestURI())
                .build();
    }

    public static <T> ApiResponse<T> any(String message) {
        return ApiResponse.any(message, null);
    }

    public static <T> ApiResponse<T> any(String message, T payload) {
        return ApiResponse.any(message, payload, HttpStatus.OK);
    }

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status) {
        return ApiResponse.any(message, payload, status, true,Instant.now(), null);
    }

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status, Boolean isSuccess) {
        return ApiResponse.any(message, payload, status, isSuccess, Instant.now(), null);
    }

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status,Boolean isSuccess, Instant timestamp) {
        return ApiResponse.any(message, payload, status, isSuccess, timestamp, null);
    }

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status,Boolean isSuccess, Instant timestamp, List<ErrorDetails> errors) {
        return ApiResponse.<T>builder()
                .isSuccess(isSuccess)
                .status(status.value())
                .payload(payload)
                .message(message)
                .timestamp(timestamp)
                .errors(errors)
                .path(getCurrentRequestUri())
                .build();
    }

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status,Boolean isSuccess, Instant timestamp, List<ErrorDetails> errors, String path) {
        return ApiResponse.<T>builder()
                .isSuccess(isSuccess)
                .status(status.value())
                .payload(payload)
                .message(message)
                .timestamp(timestamp)
                .errors(errors)
                .path(path != null ? path : getCurrentRequestUri())
                .build();
    }

    public static ApiResponse<ErrorDetails> validationError(String message, Map<String, String> details, HttpStatus status, HttpServletRequest request) {


        return ApiResponse.<ErrorDetails>builder()
                .message(message)
                .payload(null)
                .status(status.value())
                .isSuccess(false)
                .timestamp(Instant.now())
                .errors(null)
                .path(request.getRequestURI())
                .build();
    }
}
