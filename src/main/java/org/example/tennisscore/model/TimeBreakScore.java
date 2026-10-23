package org.example.tennisscore.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class TimeBreakScore implements Score {
    Map<Side, Integer> points = new HashMap<>();

    public TimeBreakScore() {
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