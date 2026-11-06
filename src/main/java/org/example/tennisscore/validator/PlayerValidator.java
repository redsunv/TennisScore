package org.example.tennisscore.validator;

import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.springframework.stereotype.Component;


@Component
public class PlayerValidator {

    public void validateName(PlayerRequestDto request) {
        String name = request.getName();

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя обязательно");
        }
        if (name.length() < 2 || name.length() > 50) {
            throw new IllegalArgumentException("Имя от 2 до 50 символов");
        }

        boolean onlyLetters = name.matches("^[A-Za-zА-Яа-яЁё\\s-]+$");

        if (!onlyLetters) {
            throw new IllegalArgumentException(
                    "Имя может содержать только буквы, пробел и дефис");
        }

    }


}



