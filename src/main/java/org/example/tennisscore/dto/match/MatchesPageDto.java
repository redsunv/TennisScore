package org.example.tennisscore.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchesPageDto {

    // Этот класс можно сделать record-ом.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    // Поля totalPages и currentPage не могут быть null, поэтому для них лучше использовать примитивный тип int вместо обёртки.

    private List<MatchDto> matches;
    private Integer currentPage;
    private Integer totalPages;
}
