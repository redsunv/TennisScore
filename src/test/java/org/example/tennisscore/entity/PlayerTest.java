package org.example.tennisscore.entity;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;


public class PlayerTest {

    @Test
    @DisplayName("Конструктор с именем устанавливает имя")
    void whenConstructorWithName_thenNameIsSet() {
        Player player = new Player("Roger Federer");

        assertThat(player.getName()).isEqualTo("Roger Federer");
        assertThat(player.getId()).isNull();
    }

    @Test
    @DisplayName("Конструктор по умолчанию создаёт пустого игрока")
    void whenNoArgsConstructor_thenFieldsAreNull() {
        Player player = new Player();

        assertThat(player.getId()).isNull();
        assertThat(player.getName()).isNull();
    }

    @Test
    @DisplayName("Сеттер и геттер имени работают")
    void whenSetName_thenGetNameReturnsSame() {
        Player player = new Player();
        player.setName("Rafael Nadal");

        assertThat(player.getName()).isEqualTo("Rafael Nadal");
    }

    @Test
    @DisplayName("Setter ID работает")
    void whenSetId_thenGetIdReturnsSame() {
        Player player = new Player();
        player.setId(42L);

        assertThat(player.getId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("toString содержит имя")
    void whenToString_thenContainsName() {
        Player player = new Player("Novak Djokovic");

        assertThat(player.toString()).contains("Novak Djokovic");
    }
}

