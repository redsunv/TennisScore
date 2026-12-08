package org.example.tennisscore.dto.player;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlayerScoreDto {

    // Этот класс можно сделать record-ом.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    // Поля games и sets не могут быть null, поэтому для них лучше использовать примитивный тип int вместо обёртки.

    private String name;
    private String points;
    private Integer games;
    private Integer sets;
    private Integer tieBreakPoints;
}
