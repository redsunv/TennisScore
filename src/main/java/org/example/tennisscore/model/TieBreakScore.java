package org.example.tennisscore.model;


import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class TieBreakScore implements Score {

    private final Map<Side, Integer> tieBreakPoints = new HashMap<>();


    public TieBreakScore() {
        tieBreakPoints.put(Side.FIRST, 0);
        tieBreakPoints.put(Side.SECOND, 0);
    }
    public int getTieBreakPoint(Side side){
        return tieBreakPoints.get(side);
    }

    public Map<Side, Integer> getTieBreakPoints() {
        return Collections.unmodifiableMap(tieBreakPoints);
    }


    @Override
    public void addPoint(Side side) {
        if (isFinished()) {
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
        for (Side side : Side.values()) {
            int currentSide = tieBreakPoints.get(side);
            int opposite = tieBreakPoints.get(side.opposite());
            if (currentSide >= 7 && currentSide - opposite >= 2) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }

}