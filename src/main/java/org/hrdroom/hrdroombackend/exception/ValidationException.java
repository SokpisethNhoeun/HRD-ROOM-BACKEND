package org.hrdroom.hrdroombackend.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;

import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class ValidationException extends RuntimeException {

    private List<ErrorDetails> fieldErrors;
    public ValidationException(String message, List<ErrorDetails> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors;
    }
}
