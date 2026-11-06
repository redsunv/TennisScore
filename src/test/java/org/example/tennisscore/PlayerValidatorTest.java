package org.example.tennisscore;

import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.example.tennisscore.validator.PlayerValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerValidatorTest {

    private final PlayerValidator validator = new PlayerValidator();

    @Test
    void validateName_shouldRejectNull() {
        PlayerRequestDto request = new PlayerRequestDto(null);

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }

    @Test
    void validateName_shouldRejectEmpty() {
        PlayerRequestDto request = new PlayerRequestDto("");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }

    @Test
    void validateName_shouldRejectBlank() {
        PlayerRequestDto request = new PlayerRequestDto("   ");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }


    @Test
    void validateName_shouldRejectDigits() {
        PlayerRequestDto request = new PlayerRequestDto("Иван123");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }

    @Test
    void validateName_shouldRejectSpecialChars() {
        PlayerRequestDto request = new PlayerRequestDto("Иван!");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }

    @Test
    void validateName_shouldRejectDotsAndDashes() {
        PlayerRequestDto request = new PlayerRequestDto(" .-  ");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }


    @Test
    void validateName_shouldRejectTooShort() {
        PlayerRequestDto request = new PlayerRequestDto("A");

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }

    @Test
    void validateName_shouldRejectTooLong() {
        PlayerRequestDto request = new PlayerRequestDto("A".repeat(51));

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(request));
    }


    @Test
    void validateName_shouldAcceptRussianName() {
        PlayerRequestDto request = new PlayerRequestDto("Иван");

        assertDoesNotThrow(() -> validator.validateName(request));
    }

    @Test
    void validateName_shouldAcceptEnglishName() {
        PlayerRequestDto request = new PlayerRequestDto("John");

        assertDoesNotThrow(() -> validator.validateName(request));
    }

    @Test
    void validateName_shouldAcceptMultiWordName() {
        PlayerRequestDto request = new PlayerRequestDto("Иван Петров");

        assertDoesNotThrow(() -> validator.validateName(request));
    }

    @Test
    void validateName_shouldAcceptHyphenatedName() {
        PlayerRequestDto request = new PlayerRequestDto("Анна-Мария");

        assertDoesNotThrow(() -> validator.validateName(request));
    }

    @Test
    void validateName_shouldAcceptMinLength() {
        PlayerRequestDto request = new PlayerRequestDto("Ab");

        assertDoesNotThrow(() -> validator.validateName(request));
    }

    @Test
    void validateName_shouldAcceptMaxLength() {
        PlayerRequestDto request = new PlayerRequestDto("A".repeat(50));

        assertDoesNotThrow(() -> validator.validateName(request));
    }
}