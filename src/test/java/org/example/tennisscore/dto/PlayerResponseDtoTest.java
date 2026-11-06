package org.example.tennisscore.dto;

import org.example.tennisscore.dto.player.PlayerResponseDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PlayerResponseDtoTest {
    @Test

    void whenConstructor_thenFieldsAreSet() {
        PlayerResponseDto dto = new PlayerResponseDto(1L, "Roger Federer");

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Roger Federer");
    }
}
