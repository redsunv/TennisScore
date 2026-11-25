package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.controllerException.BaseApiException;
import org.springframework.http.HttpStatus;
@Getter
public class DuplicatePlayerNameException extends BaseApiException {

    public DuplicatePlayerNameException() {
        super("Имена игроков не могут совпадать", HttpStatus.CONFLICT);
    }
}
