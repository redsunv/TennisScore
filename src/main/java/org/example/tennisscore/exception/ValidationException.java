package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;

@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class ValidationException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    public ValidationException() {

        // TODO: Класс исключения валидации не должен хардкодить в себе по умолчанию сообщение, предназначенное для отсутствия ID.
        super("ID обязательно", HttpStatus.BAD_REQUEST);
    }
    public ValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
