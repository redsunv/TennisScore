package org.example.tennisscore.dto.match;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.tennisscore.dto.player.PlayerScoreDto;


@Setter
@Getter
@NoArgsConstructor
public class MatchScoreResponseDto {

    // Этот класс можно сделать record-ом.

    // Суффикс Response уже подразумевает, что это объект передачи данных (DTO) для ответа,
        // поэтому использовать оба слова вместе избыточно.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    private PlayerScoreDto firstPlayer;
    private PlayerScoreDto secondPlayer;
    private String winnerName;

}
