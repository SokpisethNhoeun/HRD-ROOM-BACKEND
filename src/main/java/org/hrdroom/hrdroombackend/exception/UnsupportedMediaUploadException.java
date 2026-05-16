package org.hrdroom.hrdroombackend.exception;

import lombok.Getter;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;

@Getter
public class UnsupportedMediaUploadException extends RuntimeException {
    private final ErrorDetails errorDetails;

    public UnsupportedMediaUploadException(String message, ErrorDetails errorDetails) {
        super(message);
        this.errorDetails = errorDetails;
    }
}
