package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;

import java.util.UUID;
@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class NotFoundException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    // Не стоит хардкодить сообщения для разных сущностей в разных конструкторах.
        // NotFoundException вообще не должен ничего знать об игроках и матчах.
        // Лучше просто принимать в конструктор сообщение.

    public NotFoundException(UUID id) {
        super("Матч с id: " + id + " не найден", HttpStatus.NOT_FOUND);
    }

    public NotFoundException(Long id) {
        super("Игрок не найден: " + id, HttpStatus.NOT_FOUND);
    }
    public NotFoundException(String name) {
        super("Игрок не найден: " + name, HttpStatus.NOT_FOUND);
    }

}
