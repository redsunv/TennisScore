package org.example.tennisscore.dto.player;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class PlayerResponseDto {

    // Суффикс Response уже подразумевает, что это объект передачи данных (DTO) для ответа,
        // поэтому использовать оба слова вместе избыточно.

    // Этот класс можно сделать record-ом.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    // Название "ответ игрока" неинформативное. Лучше CreatePlayerResponse.

    private Long id;
    private String name;

}