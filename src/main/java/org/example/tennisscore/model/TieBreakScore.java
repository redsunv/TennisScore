package org.example.tennisscore.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TieBreakScore implements Score {
    private final Map<Side, Integer> points = new HashMap<>();

    public TieBreakScore() {
        points.put(Side.FIRST, 0);
        points.put(Side.SECOND, 0);
    }

    @Override
    public void addPoint(Side side) {

    }

    @Override
    public boolean isFinished() {
        return false;
    }

    @Override
    public Optional<Side> winner() {
        return Optional.empty();
    }

}