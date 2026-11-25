package org.example.tennisscore.validator;

import org.example.tennisscore.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.Locale;


@Component
public class PlayerValidator {

    public String normalizeAndValidateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя обязательно");
        }
        String[] parts = name.trim().toLowerCase(Locale.ROOT).split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1));
        }
        String normalizedName = sb.toString();

        if (normalizedName.length() < 2 || normalizedName.length() > 50) {
            throw new ValidationException("Имя от 2 до 50 символов");
        }

        if (!normalizedName.matches("^[A-Za-zА-Яа-яЁё]+(?: [A-Za-zА-Яа-яЁё]+)*$")) {
            throw new ValidationException("Имя может содержать только буквы и пробел");
        }

        return normalizedName;
    }

}



