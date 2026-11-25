package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.controllerException.BaseApiException;
import org.springframework.http.HttpStatus;

@Getter
public class PlayerAlreadyExistsException extends BaseApiException {

    public PlayerAlreadyExistsException(String name){
        super("Игрок с именем: "+ name + " уже существует" ,HttpStatus.CONFLICT);
    }
}
