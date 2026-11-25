package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.controllerException.BaseApiException;
import org.springframework.http.HttpStatus;

@Getter
public class ValidationException extends BaseApiException {
    public ValidationException() {
        super("ID обязательно", HttpStatus.BAD_REQUEST);
    }
    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
