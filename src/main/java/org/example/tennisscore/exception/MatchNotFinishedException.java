package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.controllerException.BaseApiException;
import org.springframework.http.HttpStatus;

@Getter
public class MatchNotFinishedException extends BaseApiException {
    public MatchNotFinishedException() {
        super("Матч ещё не завершён", HttpStatus.CONFLICT);
    }
}
