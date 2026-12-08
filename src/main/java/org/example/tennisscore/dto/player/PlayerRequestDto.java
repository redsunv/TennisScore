package org.example.tennisscore.dto.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRequestDto {

    // Суффикс Request уже подразумевает, что это объект передачи данных (DTO) для входящего запроса,
        // поэтому использовать оба слова вместе избыточно.

    // Этот класс можно сделать record-ом.

    // Название "запрос игрока" неинформативное. Лучше CreatePlayerRequest.

    private String name;
}
