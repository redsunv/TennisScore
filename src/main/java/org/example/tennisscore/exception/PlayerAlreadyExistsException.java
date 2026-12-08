package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;

@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class PlayerAlreadyExistsException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    public PlayerAlreadyExistsException(String name){
        super("Игрок с именем: "+ name + " уже существует" ,HttpStatus.CONFLICT);
    }
}
