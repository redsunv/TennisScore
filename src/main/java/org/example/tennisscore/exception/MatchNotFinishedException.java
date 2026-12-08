package org.example.tennisscore.exception;

import lombok.Getter;
import org.example.tennisscore.exception.error.ApiException;
import org.springframework.http.HttpStatus;

@Getter // У класса нет ни одного поля, поэтому геттер не нужен
public class MatchNotFinishedException extends ApiException {

    // Сообщения в исключениях принято писать на английском языке.

    // Удобно было бы принимать UUID матча,
        // чтобы в логах и ответе API при необходимости можно было указать конкретный ID незавершённого матча.
    public MatchNotFinishedException() {
        super("Матч ещё не завершён", HttpStatus.CONFLICT);
    }
}
