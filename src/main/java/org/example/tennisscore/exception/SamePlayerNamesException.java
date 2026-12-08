package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;
@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class SamePlayerNamesException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    public SamePlayerNamesException() {
        super("Имена игроков не могут совпадать", HttpStatus.BAD_REQUEST);
    }
}
