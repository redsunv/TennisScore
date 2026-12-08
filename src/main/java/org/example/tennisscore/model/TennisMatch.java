package org.example.tennisscore.model;


import lombok.Getter;

import java.util.*;


public class TennisMatch implements Score {

    // Другие реализации интерфейса Score называются *Score, а этот класс — TennisMatch.

    // Класс хранит в Map<Side, Integer> setsWon данные, которые являются производными от основного состояния (счёта).
        // Это нарушает Принцип Единого источника истины. Источником истины является счёт, данные в Map<Side, Integer> setsWon — это лишь следствие.
        // Хранение производных данных создаёт риск рассинхронизации: можно изменить счёт,
        // но забыть обновить Map, и объект окажется в неконсистентном состоянии.
        // Лучше удалить Map<Side, Integer> setsWon и создать методы, которые вычисляют результат на лету из текущего счёта.
        // (см. файл "ssot-principle.md" в этом же пакете)

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    // В матче всего две стороны — создавать Map для сопоставления их со счётом избыточно.
        // Можно просто хранить два поля для счёта каждой стороны.
    private final Map<Side, Integer> setsWon = new HashMap<>();
    private final List<SetScore> completedSets = new ArrayList<>();

    // Если в List<SetScore> хранить не только завершённые сеты, а вообще все,
        // то отдельное поле для текущего сета будет не нужно — последний сет всегда будет текущим.
    @Getter
    private SetScore setScore = new SetScore();

    // Лучше getPoints
    // Счёт сетов не может быть null, поэтому использование обёртки Integer здесь избыточно.
    public Integer getSetsWon(Side side) {
        return setsWon.get(side);

    }

    // Для получения счёта каждой стороны уже есть метод public Integer getSetsWon(Side side),
        // поэтому возвращать копию внутренней структуры данных избыточно и излишне расширяет публичный контракт модели.
    public Map<Side, Integer> getSetsWon() {
        return Collections.unmodifiableMap(setsWon);
    }

    // Метод используется только в тестах — это недостаточная причина его существования в коде.
    public List<SetScore> getCompletedSets() {
        return Collections.unmodifiableList(completedSets);
    }


    public TennisMatch() {
        setsWon.put(Side.FIRST, 0);
        setsWon.put(Side.SECOND, 0);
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
            throw new IllegalStateException("Матч завершен, победитель:" + winner().orElseThrow());
        }

        setScore.addPoint(side);

        if (!setScore.isFinished()) {
            return;
        }

        Side setWinner = setScore.winner().orElseThrow();
        setsWon.merge(setWinner, 1, Integer::sum);
        completedSets.add(setScore);

        if (!isFinished()) {
            setScore = new SetScore();
        }
    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        for (Side side : Side.values()) {
            if (setsWon.get(side) >= 2) {
                return Optional.of(side);
            }

        }
        return Optional.empty();
    }
}
