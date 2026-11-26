package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;

@Getter
public class ValidationException extends ApiException {
    public ValidationException() {
        super("ID обязательно", HttpStatus.BAD_REQUEST);
    }
    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
