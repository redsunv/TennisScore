package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;
@Getter
public class SamePlayerNamesException extends ApiException {

    public SamePlayerNamesException() {
        super("Имена игроков не могут совпадать", HttpStatus.BAD_REQUEST);
    }
}
