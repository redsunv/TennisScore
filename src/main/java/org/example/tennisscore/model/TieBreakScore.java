package org.example.tennisscore.model;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class TieBreakScore implements Score {

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    // В тай-брейке всего две стороны — создавать Map для сопоставления их со счётом избыточно.
        // Можно просто хранить два поля для счёта каждой стороны.
    private final Map<Side, Integer> tieBreakPoints = new HashMap<>();


    public TieBreakScore() {
        tieBreakPoints.put(Side.FIRST, 0);
        tieBreakPoints.put(Side.SECOND, 0);
    }

    // Можно назвать getPoints
    public int getTieBreakPoint(Side side){
        return tieBreakPoints.get(side);
    }

    // Для получения счёта каждой стороны уже есть метод public int getTieBreakPoint(Side side),
        // поэтому возвращать копию внутренней структуры данных избыточно и излишне расширяет публичный контракт модели.
    public Map<Side, Integer> getTieBreakPoints() {
        return Collections.unmodifiableMap(tieBreakPoints);
    }


    @Override
    public void addPoint(Side side) {
        if (isFinished()) {

            // Сообщения в исключениях принято писать на английском языке.
            // Для слоя доменных моделей лучше использовать специально созданные исключения,
                // чтобы была возможность обрабатывать их отдельно от стандартных IllegalStateException.
                // В этом проекте это не критично.
            // Метод isFinished выполняет проверку winner().isPresent(), поэтому .orElseThrow() здесь избыточно.
                // А также если в аргументе есть сомнения, то стоит проверить его отдельно и
                // выбросить подходящее исключение с осмысленным сообщением ДО передачи в другой метод или конструктор.
            throw new IllegalStateException("Игра закончена, победитель:" + winner().orElseThrow());
        }

        tieBreakPoints.merge(side, 1, Integer::sum);

    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {

        // Так читалось бы лучше:
        /*
        if (isWin(Side.FIRST)) {
            return Optional.of(Side.FIRST);
        }
        if (isWin(Side.SECOND)) {
            return Optional.of(Side.SECOND);
        }
        return Optional.empty();
         */

        for (Side side : Side.values()) {
            int currentSide = tieBreakPoints.get(side);
            int opposite = tieBreakPoints.get(side.opposite());

            // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
                // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
            if (currentSide >= 7 && currentSide - opposite >= 2) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }

}