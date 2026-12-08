package org.example.tennisscore.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchDto {

    // Этот класс можно сделать record-ом.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    // Лучше FinishedMatchDto.

    private String firstPlayerName;
    private String secondPlayerName;
    private String winnerName;
}
