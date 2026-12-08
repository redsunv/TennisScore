package org.example.tennisscore.dto.match;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;
@Getter
@Setter
public class CreatedMatchResponseDto {

    // Этот класс можно сделать record-ом.

    // Суффикс Response уже подразумевает, что это объект передачи данных (DTO) для ответа,
        // поэтому использовать оба слова вместе избыточно.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    private UUID id;
}
