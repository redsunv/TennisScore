package org.example.tennisscore.exception.controllerException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseApiException.class)
    public ResponseEntity<ErrorResponseDto> handleBaseApiException(BaseApiException exception){
        return ResponseEntity.status(exception.getStatus())
                .body(new ErrorResponseDto(exception.getMessage()));
    }

    }
