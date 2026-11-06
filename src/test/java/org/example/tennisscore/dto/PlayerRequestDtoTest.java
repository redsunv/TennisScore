package org.example.tennisscore.dto;

import org.example.tennisscore.dto.player.PlayerRequestDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PlayerRequestDtoTest {
    @Test
    void whenConstructor_thenNameIsSet() {
        PlayerRequestDto dto = new PlayerRequestDto("Roger Federer");

        assertThat(dto.getName()).isEqualTo("Roger Federer");
    }

    @Test
    void whenSetName_thenNameChanges() {
        PlayerRequestDto dto = new PlayerRequestDto("X");
        dto.setName("Roger Federer");

        assertThat(dto.getName()).isEqualTo("Roger Federer");
    }


}

