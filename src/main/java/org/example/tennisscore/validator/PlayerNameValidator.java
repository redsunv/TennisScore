package org.example.tennisscore.validator;

import org.example.tennisscore.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;


@Component
public class PlayerNameValidator {

    public String normalizeAndValidate(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя обязательно");
        }

        String normalizedName = Arrays.stream(name.trim().split("\\s+"))
                .filter(p -> !p.isEmpty())
                .map(p -> Character.toUpperCase(p.charAt(0)) + p.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));

        boolean badLength = normalizedName.length() < 2 || normalizedName.length() > 50;
        boolean badChars  = !normalizedName.matches("^[A-Za-zА-Яа-яЁё]+(?: [A-Za-zА-Яа-яЁё]+)*$");

        if (badLength || badChars) {
            throw new ValidationException(
                    "Имя должно содержать от 2 до 50 символов и состоять только из букв и пробелов");
        }

        return normalizedName;
    }

}



