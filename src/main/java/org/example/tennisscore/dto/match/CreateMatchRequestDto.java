package org.example.tennisscore.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateMatchRequestDto {

    // Суффикс Request уже подразумевает, что это объект передачи данных (DTO) для входящего запроса,
        // поэтому использовать оба слова вместе избыточно.

    // Этот класс можно сделать record-ом.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    private String firstPlayerName;
    private String secondPlayerName;
}
