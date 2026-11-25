package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.controllerException.BaseApiException;
import org.springframework.http.HttpStatus;

import java.util.UUID;
@Getter
public class NotFoundException extends BaseApiException {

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
