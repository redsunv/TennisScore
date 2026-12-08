package org.example.tennisscore.model;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class GameScore implements Score {

    // Значения enum можно сравнивать через == вместо equals.

    // В гейме всего две стороны — создавать Map для сопоставления их со счётом избыточно.
        // Можно просто хранить два поля для счёта каждой стороны.
    private final Map<Side, Point> points = new HashMap<>();
    private Side winnerSide;

    public GameScore() {
        points.put(Side.FIRST, Point.ZERO);
        points.put(Side.SECOND, Point.ZERO);
    }

    // Можно назвать getPoints
    public Point getPoint(Side side) {
        return points.get(side);

    }

    // Для получения счёта каждой стороны уже есть метод public Point getPoint(Side side),
        // поэтому возвращать копию внутренней структуры данных избыточно и излишне расширяет публичный контракт модели.
    public Map<Side, Point> getPoints() {
        return Collections.unmodifiableMap(points);
    }

    @Override
    public void addPoint(Side side) {
        if (isFinished()) {

            // Сообщения в исключениях принято писать на английском языке.
            // Для слоя доменных моделей лучше использовать специально созданные исключения,
                // чтобы была возможность обрабатывать их отдельно от стандартных IllegalStateException.
                // В этом проекте это не критично.
            throw new IllegalStateException("Игра закончена, победитель:" + winnerSide);
        }

        Point currentPoint = points.get(side);

        // Логика для ZERO, FIFTEEN, THIRTY дублируется по сути.
            // Стоит придумать, как вынести её во вспомогательный метод, который можно переиспользовать.
        switch (currentPoint) {
            case ZERO -> points.put(side, Point.FIFTEEN);

            case FIFTEEN -> points.put(side, Point.THIRTY);

            case THIRTY -> points.put(side, Point.FORTY);

            // Логика проверки "является ли счёт оппонента равным x" дублируется в нескольких местах и сложно читается.
                // Стоит придумать, как вынести её во вспомогательный метод, который можно переиспользовать.
            case FORTY -> {

                // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
                    // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
                if (!points.get(side.opposite()).equals(Point.FORTY)
                        && (!points.get(side.opposite()).equals(Point.ADVANTAGE))) {
                    winnerSide = side;

                // Выражение с передачей вызова метода в качестве аргумента в другой метод ухудшают читаемость.
                    // В таких случаях стоит вводить промежуточные переменные с понятными названиями.
                } else if (points.get(side.opposite()).equals(Point.ADVANTAGE)) {

                    // Здесь по ключу side уже лежит Point.FORTY,
                        // поэтому явная установка этого же значения может сбить с толку — не нужно этого делать.
                    points.put(side, Point.FORTY);

                    points.put(side.opposite(), Point.FORTY);
                } else if (points.get(side.opposite()).equals(Point.FORTY)) {
                    points.put(side, Point.ADVANTAGE);
                }

            }
            case ADVANTAGE -> {
                if (points.get(side.opposite()).equals(Point.FORTY)) {
                    winnerSide = side;

                } else {

                    // Сообщения в исключениях принято писать на английском языке.
                    // Для слоя доменных моделей лучше использовать специально созданные исключения,
                        // чтобы была возможность обрабатывать их отдельно от стандартных IllegalStateException.
                        // В этом проекте это не критично.
                    // В сообщении ошибочно выводится сторона оппонента (FIRST/SECOND), а не его счёт,
                        // хотя по смыслу сообщения намерение было показать именно некорректный счёт.
                    throw new IllegalStateException(
                            "Некорректное состояние: ADVANTAGE против " + side.opposite());
                }

            }
        }
    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        return Optional.ofNullable(winnerSide);
    }

}
