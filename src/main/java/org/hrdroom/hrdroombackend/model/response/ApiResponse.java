package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.time.Instant;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(value = {"message", "payload", "status"})
@Builder
public class ApiResponse<T> {
    private String message;
    private T payload;
    private HttpStatus status;
    private Boolean isSuccess;
    private Instant timestamp;
    private Object error;
    private String path;

    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.any(message, null);
    }

    public static <T> ApiResponse<T> success(String message, T payload) {
        return ApiResponse.any(message, payload);
    }

    public static <T> ApiResponse<T> success(String message, T payload, HttpStatus status) {
        return ApiResponse.any(message, payload, status, true);
    }

    public static ApiResponse<ErrorDetails> error( String message, HttpStatus status) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                                            .message(message)
                                            .status(status.value())
                                            .message(message).build();
        return ApiResponse.any(message, null, status, false, null, errorDetails);
    }

    public static ApiResponse<ErrorDetails> error(String message, HttpStatus status, HttpServletRequest request) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                                            .status(status.value())
                                            .message(message)
                                            .instance(request.getRequestURI())
                                            .message(message).build();
        return ApiResponse.any(message, null, status, false, null, errorDetails);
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

    public static <T> ApiResponse<T> any(String message, T payload, HttpStatus status,Boolean isSuccess, Instant timestamp, Object error) {
        return ApiResponse.<T>builder()
                .isSuccess(isSuccess)
                .status(status)
                .payload(payload)
                .message(message)
                .timestamp(timestamp)
                .error(error)
                .build();
    }

    public static ApiResponse<ErrorDetails> validationError(
            String message,
            Map<String, String> details,
            HttpStatus status,
            HttpServletRequest request
    ) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                .message(message)
                .instance(request.getRequestURI())
                .status(status.value())
                .timestamp(Instant.now())
                .details(details)
                .build();

        return ApiResponse.<ErrorDetails>builder()
                .message(message)
                .payload(null)
                .status(status)
                .isSuccess(false)
                .timestamp(Instant.now())
                .error(errorDetails)
                .path(request.getRequestURI())
                .build();
    }
}
