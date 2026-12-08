package org.example.tennisscore.exception.error;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Класс можно перенести в пакет exception. Дополнительный пакет error не добавляет никакой ценности.

    // TODO: Набор обрабатываемых исключений неполный.
        // Стоит добавить обработку и других возможных исключений, в том числе общий обработчик
        // для всех непредвиденных ошибок (Exception), чтобы клиент никогда не получал stack trace.

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponseDto> handleApiException(ApiException exception){
        return ResponseEntity.status(exception.getStatus())
                .body(new ErrorResponseDto(exception.getMessage()));
    }

    }
