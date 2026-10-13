package org.example.tennisscore.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class PlayerAlreadyExistsException extends RuntimeException {

    public PlayerAlreadyExistsException(String s){
        super("Игрок с таким именем уже существует: " + s);
    }
}
