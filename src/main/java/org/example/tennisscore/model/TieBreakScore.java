package org.example.tennisscore.model;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Getter
public class TieBreakScore implements Score {

    private final Map<Side, Integer> tieBreakPoints = new HashMap<>();
    private Side winnerSide;


    public TieBreakScore() {
        tieBreakPoints.put(Side.FIRST, 0);
        tieBreakPoints.put(Side.SECOND, 0);
    }

    @Override
    public void addPoint(Side side) {
        if (isFinished()) {
            throw new IllegalStateException("Игра закончена, победитель:" + winnerSide);
        }

        tieBreakPoints.merge(side, 1, Integer::sum);

        int currentSide = tieBreakPoints.get(side);
        int opposite = tieBreakPoints.get(side.opposite());

        if (currentSide >= 7 && currentSide - opposite >= 2) {
            winnerSide = side;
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