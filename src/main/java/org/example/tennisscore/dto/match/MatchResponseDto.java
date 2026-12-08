package org.example.tennisscore.dto.match;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponseDto {

    // Этот класс можно сделать record-ом.

    // Суффикс Response уже подразумевает, что это объект передачи данных (DTO) для ответа,
        // поэтому использовать оба слова вместе избыточно.

    // В объектах DTO лучше не иметь сеттеров без крайней необходимости (которой в этом проекте нет),
        // чтобы не было возможности забыть установить одно из полей.

    // Название "ответ матча" неинформативное.

    // TODO: Этот класс используется для возврата из метода репозитория.
        // Репозиторий в этом проекте должен возвращать только JPA Entity, поэтому этот класс не должен существовать.
        // А также классы, объекты которых не передаются за пределы приложения не являются DTO —
        // они скорее относятся к внутренним моделям (например сервиса) и должны располагаться в соответствующем месте
        // и иметь более подходящие названия.

    private Long id;
    private String firstPlayerName;
    private String secondPlayerName;
    private String winnerName;
}
