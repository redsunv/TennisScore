package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;
@Getter
public class MatchAlreadyFinishedException extends ApiException {

    public MatchAlreadyFinishedException(String name){
        super("Игра уже завершена, победитель: " + name,HttpStatus.CONFLICT);
    }
    public MatchAlreadyFinishedException(){
        super("Игра уже завершена" ,HttpStatus.CONFLICT);
    }


}



