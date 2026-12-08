package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;
@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class MatchAlreadyFinishedException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    // При вызове этого конструктора из клиентского кода не понять, что в строке он ожидает имя победителя матча.
        // Лучше удалить этот конструктор или принимать всё сообщение целиком.
    public MatchAlreadyFinishedException(String name){
        super("Игра уже завершена, победитель: " + name,HttpStatus.CONFLICT);
    }
    public MatchAlreadyFinishedException(){
        super("Игра уже завершена" ,HttpStatus.CONFLICT);
    }


}



