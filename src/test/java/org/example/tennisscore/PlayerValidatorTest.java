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
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectEmpty() {
        PlayerRequestDto request = new PlayerRequestDto("");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectBlank() {
        PlayerRequestDto request = new PlayerRequestDto("   ");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectDigits() {
        PlayerRequestDto request = new PlayerRequestDto("Иван123");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectSpecialChars() {
        PlayerRequestDto request = new PlayerRequestDto("Иван!");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectDotsAndDashes() {
        PlayerRequestDto request = new PlayerRequestDto(" .-  ");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectTooShort() {
        PlayerRequestDto request = new PlayerRequestDto("A");
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldRejectTooLong() {
        PlayerRequestDto request = new PlayerRequestDto("A".repeat(51));
        String name = request.getName();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptRussianName() {
        PlayerRequestDto request = new PlayerRequestDto("Иван");
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptEnglishName() {
        PlayerRequestDto request = new PlayerRequestDto("John");
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptMultiWordName() {
        PlayerRequestDto request = new PlayerRequestDto("Иван Петров");
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptHyphenatedName() {
        PlayerRequestDto request = new PlayerRequestDto("Анна-Мария");
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptMinLength() {
        PlayerRequestDto request = new PlayerRequestDto("Ab");
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }

    @Test
    void validateName_shouldAcceptMaxLength() {
        PlayerRequestDto request = new PlayerRequestDto("A".repeat(50));
        String name = request.getName();

        assertDoesNotThrow(() -> validator.validateName(name));
    }
}
