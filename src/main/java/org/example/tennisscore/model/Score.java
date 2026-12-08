package org.example.tennisscore.model;



import java.util.Optional;

public interface Score {

    // Реализация метода isFinished() одинаковая во всех классах, реализующих этот интерфейс.
        // Стоит придумать, как избавиться от такого дублирования.

    void addPoint(Side side);
    boolean isFinished();
   Optional<Side> winner();

}
