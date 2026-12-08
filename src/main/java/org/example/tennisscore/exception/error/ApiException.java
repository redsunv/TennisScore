package org.example.tennisscore.exception.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public class ApiException extends RuntimeException {

    // Класс можно перенести в пакет exception. Дополнительный пакет error не добавляет никакой ценности.

    private final HttpStatus status;

    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
