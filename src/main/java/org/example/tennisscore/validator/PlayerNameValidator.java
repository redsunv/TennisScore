package org.example.tennisscore.validator;

import org.example.tennisscore.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;


@Component
public class PlayerNameValidator {

    // TODO: Валидатор нарушает Принцип единой ответственности:
        // Он занимается одновременно и валидацией и нормализацией имени.
        // Стоит разнести эти ответственности на разные компоненты.
        // Валидацию можно реализовать через аннотации над входным DTO.

    public String normalizeAndValidate(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя обязательно");
        }

        // Нет смысла выполнять нормализацию, если имя потом не пройдёт по длине.
            // Сначала нужно выполнить все проверки, а затем приводить имя к стандарту.
        String normalizedName = Arrays.stream(name.trim().split("\\s+"))
                .filter(p -> !p.isEmpty()) // после name.trim().split("\\s+") пустых элементов в массиве гарантированно не будет
                .map(p -> Character.toUpperCase(p.charAt(0)) + p.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" "));

        // Границы длины 2 и 50 лучше вынести в private static final константы
        boolean badLength = normalizedName.length() < 2 || normalizedName.length() > 50;

        // Вызов String.matches() при каждом запросе заново компилирует регулярное выражение.
            // Лучше вынести его в private static final Pattern NAME_PATTERN = Pattern.compile().
        // Реальные имена могут содержать дефисы, точки и апострофы — можно разрешить их использование.
        boolean badChars  = !normalizedName.matches("^[A-Za-zА-Яа-яЁё]+(?: [A-Za-zА-Яа-яЁё]+)*$");

        if (badLength || badChars) {

            // Для разных нарушений можно задать разные сообщения.
            // Значения в сообщении лучше не хардкодить, а подставлять из созданных констант.
            throw new ValidationException(
                    "Имя должно содержать от 2 до 50 символов и состоять только из букв и пробелов");
        }

        return normalizedName;
    }

}



