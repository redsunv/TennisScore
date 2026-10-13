package org.example.tennisscore.entity;

import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;


public class PlayerTest {

    @Test
    void whenConstructorWithName_thenNameIsSet() {
        Player player = new Player("Roger Federer");

        assertThat(player.getName()).isEqualTo("Roger Federer");
        assertThat(player.getId()).isNull();
    }

    @Test
    void whenNoArgsConstructor_thenFieldsAreNull() {
        Player player = new Player();

        assertThat(player.getId()).isNull();
        assertThat(player.getName()).isNull();
    }

    @Test
    void whenSetName_thenGetNameReturnsSame() {
        Player player = new Player();
        player.setName("Rafael Nadal");

        assertThat(player.getName()).isEqualTo("Rafael Nadal");
    }

    @Test
    void whenSetId_thenGetIdReturnsSame() {
        Player player = new Player();
        player.setId(42L);

        assertThat(player.getId()).isEqualTo(42L);
    }

    @Test
    void whenToString_thenContainsName() {
        Player player = new Player("Novak Djokovic");

        assertThat(player.toString()).contains("Novak Djokovic");
    }
}

