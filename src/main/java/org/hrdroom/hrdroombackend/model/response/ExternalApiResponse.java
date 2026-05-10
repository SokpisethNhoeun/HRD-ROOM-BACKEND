package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExternalApiResponse<T> {
    private Boolean success;
    private String message;
    private Integer statusCode;
    private T data;
    private Instant timestamp;
    private String errorCode;
    private String path;
    private Object details;
}
