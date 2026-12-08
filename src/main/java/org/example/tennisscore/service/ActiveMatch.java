package org.example.tennisscore.service;


import lombok.Getter;
import org.example.tennisscore.entity.Player;
import org.example.tennisscore.exception.MatchNotFinishedException;
import org.example.tennisscore.exception.NotFoundException;
import org.example.tennisscore.model.Side;
import org.example.tennisscore.model.TennisMatch;

import java.util.*;


public class ActiveMatch {

    // Класс не является сервисом, поэтому лучше перенести его в пакет model.

    // TODO: Класс работает с JPA Entity.
        // Это нарушает границы между слоями приложения и Принцип разделения ответственности
        // (см. файл "separation-of-concerns-principle.md" в этом же пакете)
        // Для представления игрока в слое моделей должен использоваться класс модели игрока, а не его JPA Entity.

    // Нет метода addPoint(side).
        // Из-за этого сервисный слой вынужден вытаскивать внутренний tennisMatch
        // через activeMatch.getTennisMatch().addPoint(side), что нарушает закон Деметры и инкапсуляцию.

    @Getter
    private final UUID id;

    // В матче всего две стороны — создавать Map для сопоставления их с игроками избыточно.
        // Можно просто хранить два поля для каждого игрока.
    private final Map<Side, Player> players;

    // Изменяемый (mutable) объект счёта матча отдаётся наружу для получения счёта в нём.
        // Это нарушает инкапсуляцию и позволяет внешнему коду менять счёт в обход ActiveMatch.
        // Есть несколько подходов для чтения счёта извне — или позволить мапперу
        // получать все объекты моделей и напрямую запрашивать у них счёт,
        // или в верхнем классе (ActiveMatch) создать все методы, возвращающие счёт на каждом этапе.
        // Оба решения компромиссные.
        // Третий вариант — создать классы, хранящие пары значений счёта и возвращать из верхнего уровня (ActiveMatch) их.
        // Этот вариант тоже имеет свои минусы, но зато не отдаёт классы моделей за пределы их слоя.
    @Getter
    private final TennisMatch tennisMatch = new TennisMatch();

    // Этот метод нигде не используется и не является важной частью публичного контракта этого класса, поэтому его стоит удалить.
    public Map<Side, Player> getPlayers() {
        return Collections.unmodifiableMap(players);
    }

    public ActiveMatch(Player firstPlayer, Player secondPlayer) {
        this.id = UUID.randomUUID();
        this.players = new EnumMap<>(Side.class);
        this.players.put(Side.FIRST, firstPlayer);
        this.players.put(Side.SECOND, secondPlayer);
    }

    public Player getPlayer(Side side) {
        return players.get(side);
    }

    // Чуть точнее будет getSideByName
    public Side getSideOfName(String name) {
        for (Map.Entry<Side, Player> entry : players.entrySet()) {
            if (Objects.equals(entry.getValue().getName(), name)) {
                return entry.getKey();
            }
        }
        throw new NotFoundException(name);
    }

    // Можно просто getWinner
    public Player getWinnerPlayer() {

        // Можно записать так:
        /*
        return tennisMatch.winner()
                .map(this::getPlayer)
                .orElseThrow(MatchNotFinishedException::new);
         */
        // Это лучше читается и избавляет от двойного вызова tennisMatch.winner().

        // Тело блока if всегда нужно оборачивать в {}
        if (tennisMatch.winner().isEmpty())
            throw new MatchNotFinishedException();

        return getPlayer(tennisMatch.winner().get());
    }


}